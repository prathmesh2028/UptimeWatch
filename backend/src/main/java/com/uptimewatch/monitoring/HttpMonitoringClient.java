package com.uptimewatch.monitoring;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpConnectTimeoutException;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Component
public class HttpMonitoringClient {

    private static final Logger logger = LoggerFactory.getLogger(HttpMonitoringClient.class);

    private static final String USER_AGENT = "UptimeWatch-Monitor/1.0 (+https://uptimewatch.com)";
    private static final int MAX_REDIRECTS = 5;
    private static final int CONNECT_TIMEOUT_SECONDS = 5;

    private final SafeUrlValidator safeUrlValidator;
    private final int defaultTimeoutSeconds;
    private final int maxRedirects;

    public HttpMonitoringClient(
            SafeUrlValidator safeUrlValidator,
            @Value("${monitoring.timeout.seconds:10}") int defaultTimeoutSeconds,
            @Value("${monitoring.max.redirects:5}") int maxRedirects) {
        this.safeUrlValidator = safeUrlValidator;
        this.defaultTimeoutSeconds = defaultTimeoutSeconds;
        this.maxRedirects = maxRedirects;
    }

    public MonitoringResult checkUrl(String urlString, int timeoutSeconds, int expectedStatusMin, int expectedStatusMax) {
        SafeUrlValidator.ValidationResult validation = safeUrlValidator.validate(urlString);
        if (!validation.isValid()) {
            logger.warn("URL validation failed: {}", validation.getError());
            return MonitoringResult.builder()
                    .result(CheckResult.DOWN)
                    .errorCode(MonitorErrorCode.SSRF_BLOCKED)
                    .errorMessage(validation.getError())
                    .checkedAt(Instant.now())
                    .build();
        }

        URI currentUri = validation.getUri();
        Set<URI> visitedUris = new HashSet<>();
        int redirectCount = 0;

        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(CONNECT_TIMEOUT_SECONDS))
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();

        while (redirectCount <= maxRedirects) {
            if (visitedUris.contains(currentUri)) {
                logger.warn("Redirect loop detected at: {}", currentUri);
                return MonitoringResult.builder()
                        .result(CheckResult.DOWN)
                        .errorCode(MonitorErrorCode.REDIRECT_LIMIT_EXCEEDED)
                        .errorMessage("Redirect loop detected")
                        .checkedAt(Instant.now())
                        .build();
            }

            visitedUris.add(currentUri);

            SafeUrlValidator.ValidationResult redirectValidation = safeUrlValidator.validate(currentUri.toString());
            if (!redirectValidation.isValid()) {
                logger.warn("Redirect target validation failed: {}", redirectValidation.getError());
                return MonitoringResult.builder()
                        .result(CheckResult.DOWN)
                        .errorCode(MonitorErrorCode.UNSAFE_REDIRECT_DESTINATION)
                        .errorMessage(redirectValidation.getError())
                        .checkedAt(Instant.now())
                        .build();
            }

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(currentUri)
                    .GET()
                    .header("User-Agent", USER_AGENT)
                    .timeout(Duration.ofSeconds(timeoutSeconds))
                    .build();

            Instant startTime = Instant.now();

            try {
                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

                long responseTimeMs = Duration.between(startTime, Instant.now()).toMillis();
                int statusCode = response.statusCode();

                if (isRedirect(statusCode)) {
                    String location = response.headers().firstValue("Location").orElse(null);
                    if (location == null) {
                        logger.warn("Redirect status {} but no Location header", statusCode);
                        return MonitoringResult.builder()
                                .result(CheckResult.DOWN)
                                .errorCode(MonitorErrorCode.INVALID_REDIRECT)
                                .errorMessage("Redirect without Location header")
                                .responseTimeMs(responseTimeMs)
                                .httpStatusCode(statusCode)
                                .checkedAt(startTime)
                                .build();
                    }

                    try {
                        URI redirectUri = currentUri.resolve(location);
                        redirectCount++;

                        if (redirectCount > maxRedirects) {
                            logger.warn("Maximum redirects exceeded for: {}", urlString);
                            return MonitoringResult.builder()
                                    .result(CheckResult.DOWN)
                                    .errorCode(MonitorErrorCode.REDIRECT_LIMIT_EXCEEDED)
                                    .errorMessage("Maximum redirects exceeded")
                                    .responseTimeMs(responseTimeMs)
                                    .httpStatusCode(statusCode)
                                    .checkedAt(startTime)
                                    .build();
                        }

                        logger.debug("Following redirect {} to {}", statusCode, redirectUri);
                        currentUri = redirectUri;
                        continue;

                    } catch (IllegalArgumentException e) {
                        logger.warn("Invalid redirect Location header: {}", location);
                        return MonitoringResult.builder()
                                .result(CheckResult.DOWN)
                                .errorCode(MonitorErrorCode.INVALID_REDIRECT)
                                .errorMessage("Invalid redirect Location header")
                                .responseTimeMs(responseTimeMs)
                                .httpStatusCode(statusCode)
                                .checkedAt(startTime)
                                .build();
                    }
                }

                if (statusCode >= expectedStatusMin && statusCode <= expectedStatusMax) {
                    logger.debug("Health check successful: {} returned {} in {}ms", urlString, statusCode, responseTimeMs);
                    return MonitoringResult.builder()
                            .result(CheckResult.UP)
                            .responseTimeMs(responseTimeMs)
                            .httpStatusCode(statusCode)
                            .checkedAt(startTime)
                            .build();
                } else {
                    logger.debug("Health check failed: {} returned {} (expected {}-{})", urlString, statusCode, expectedStatusMin, expectedStatusMax);
                    return MonitoringResult.builder()
                            .result(CheckResult.DOWN)
                            .errorCode(MonitorErrorCode.HTTP_STATUS_OUT_OF_RANGE)
                            .errorMessage("HTTP status " + statusCode + " outside expected range " + expectedStatusMin + "-" + expectedStatusMax)
                            .responseTimeMs(responseTimeMs)
                            .httpStatusCode(statusCode)
                            .checkedAt(startTime)
                            .build();
                }

            } catch (HttpConnectTimeoutException e) {
                logger.debug("Connection timeout for: {}", urlString);
                return MonitoringResult.builder()
                        .result(CheckResult.DOWN)
                        .errorCode(MonitorErrorCode.CONNECTION_TIMEOUT)
                        .errorMessage("Connection timeout")
                        .checkedAt(startTime)
                        .build();

            } catch (HttpTimeoutException e) {
                logger.debug("Request timeout for: {}", urlString);
                return MonitoringResult.builder()
                        .result(CheckResult.DOWN)
                        .errorCode(MonitorErrorCode.READ_TIMEOUT)
                        .errorMessage("Request timeout")
                        .checkedAt(startTime)
                        .build();

            } catch (IOException e) {
                logger.debug("Connection failed for: {} - {}", urlString, e.getMessage());
                return MonitoringResult.builder()
                        .result(CheckResult.DOWN)
                        .errorCode(MonitorErrorCode.CONNECTION_FAILED)
                        .errorMessage("Connection failed: " + e.getMessage())
                        .checkedAt(startTime)
                        .build();

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.warn("Health check interrupted for: {}", urlString);
                return MonitoringResult.builder()
                        .result(CheckResult.DOWN)
                        .errorCode(MonitorErrorCode.UNKNOWN_ERROR)
                        .errorMessage("Check interrupted")
                        .checkedAt(startTime)
                        .build();
            }
        }

        return MonitoringResult.builder()
                .result(CheckResult.DOWN)
                .errorCode(MonitorErrorCode.REDIRECT_LIMIT_EXCEEDED)
                .errorMessage("Maximum redirects exceeded")
                .checkedAt(Instant.now())
                .build();
    }

    private boolean isRedirect(int statusCode) {
        return statusCode == 301 || statusCode == 302 || statusCode == 303 || statusCode == 307 || statusCode == 308;
    }
}
