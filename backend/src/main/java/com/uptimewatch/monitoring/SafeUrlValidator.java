package com.uptimewatch.monitoring;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.net.InetAddress;
import java.net.Inet6Address;
import java.net.URI;
import java.net.UnknownHostException;
import java.util.HashSet;
import java.util.Set;

@Component
public class SafeUrlValidator {

    private static final Logger logger = LoggerFactory.getLogger(SafeUrlValidator.class);

    private static final Set<Integer> ALLOWED_PORTS = Set.of(80, 443);

    private static final Set<String> ALLOWED_SCHEMES = Set.of("http", "https");

    private static final Set<String> BLOCKED_SCHEMES = Set.of(
            "file", "ftp", "javascript", "data", "mailto", "gopher", "dict", "ldap"
    );

    private static final Set<String> CLOUD_METADATA_ENDPOINTS = Set.of(
            "metadata.google.internal",
            "169.254.169.254",
            "metadata.azure.com",
            "metadata.ec2.internal"
    );

    public ValidationResult validate(String urlString) {
        try {
            URI uri = URI.create(urlString);

            String scheme = uri.getScheme();
            if (scheme == null) {
                return ValidationResult.failure("URL scheme is missing");
            }

            String normalizedScheme = scheme.toLowerCase();

            if (BLOCKED_SCHEMES.contains(normalizedScheme)) {
                return ValidationResult.failure("Blocked URL scheme: " + normalizedScheme);
            }

            if (!ALLOWED_SCHEMES.contains(normalizedScheme)) {
                return ValidationResult.failure("Unsupported URL scheme: " + normalizedScheme);
            }

            String host = uri.getHost();
            if (host == null) {
                return ValidationResult.failure("URL host is missing");
            }

            String normalizedHost = host.toLowerCase();

            if (normalizedHost.contains("@") || urlString.contains("@")) {
                return ValidationResult.failure("URL contains embedded credentials");
            }

            int port = uri.getPort();
            if (port == -1) {
                port = normalizedScheme.equals("https") ? 443 : 80;
            }

            if (!ALLOWED_PORTS.contains(port)) {
                return ValidationResult.failure("Port " + port + " is not allowed");
            }

            if (CLOUD_METADATA_ENDPOINTS.contains(normalizedHost)) {
                return ValidationResult.failure("Cloud metadata endpoint is blocked");
            }

            InetAddress[] addresses = InetAddress.getAllByName(normalizedHost);
            for (InetAddress address : addresses) {
                if (!isPublicAddress(address)) {
                    return ValidationResult.failure("Destination resolves to non-public address: " + address.getHostAddress());
                }
            }

            return ValidationResult.success(uri);

        } catch (IllegalArgumentException e) {
            logger.warn("Invalid URL format: {}", urlString);
            return ValidationResult.failure("Invalid URL format");
        } catch (UnknownHostException e) {
            logger.warn("DNS resolution failed for URL: {}", urlString);
            return ValidationResult.failure("DNS resolution failed");
        }
    }

    public boolean isPublicAddress(InetAddress address) {
        String hostAddress = address.getHostAddress();

        if (address.isLoopbackAddress()) {
            return false;
        }

        if (address.isLinkLocalAddress()) {
            return false;
        }

        if (address.isSiteLocalAddress()) {
            return false;
        }

        if (address.isAnyLocalAddress()) {
            return false;
        }

        if (address.isMulticastAddress()) {
            return false;
        }

        if (address instanceof Inet6Address) {
            Inet6Address ipv6 = (Inet6Address) address;

            if (ipv6.isIPv4CompatibleAddress()) {
                byte[] bytes = ipv6.getAddress();
                String ipv4Str = String.format("%d.%d.%d.%d",
                        bytes[12] & 0xFF, bytes[13] & 0xFF, bytes[14] & 0xFF, bytes[15] & 0xFF);
                return isPublicIPv4(ipv4Str);
            }

            if (isIPv6UniqueLocal(ipv6)) {
                return false;
            }

            if (isIPv6Documentation(ipv6)) {
                return false;
            }
        }

        return isPublicIPv4(hostAddress);
    }

    private boolean isPublicIPv4(String ipv4) {
        String[] parts = ipv4.split("\\.");
        if (parts.length != 4) {
            return false;
        }

        try {
            int first = Integer.parseInt(parts[0]);
            int second = Integer.parseInt(parts[1]);

            if (first == 10) {
                return false;
            }

            if (first == 172 && second >= 16 && second <= 31) {
                return false;
            }

            if (first == 192 && second == 168) {
                return false;
            }

            if (first == 127) {
                return false;
            }

            if (first == 169 && second == 254) {
                return false;
            }

            if (first == 0) {
                return false;
            }

            if (first == 100 && second >= 64 && second <= 127) {
                return false;
            }

            if (first == 192 && (second == 0 || second == 2)) {
                return false;
            }

            if (first == 198 && (second == 18 || second == 51)) {
                return false;
            }

            if (first == 203 && second == 0 && Integer.parseInt(parts[2]) == 113) {
                return false;
            }

            if (first >= 224 && first <= 239) {
                return false;
            }

            if (first >= 240 && first <= 255) {
                return false;
            }

            return true;

        } catch (NumberFormatException e) {
            return false;
        }
    }

    private boolean isIPv6UniqueLocal(Inet6Address address) {
        byte[] bytes = address.getAddress();
        return (bytes[0] & 0xFC) == 0xFC;
    }

    private boolean isIPv6Documentation(Inet6Address address) {
        byte[] bytes = address.getAddress();
        return bytes[0] == 0x20 && bytes[1] == 0x01 && bytes[2] == 0x0D && bytes[3] == (byte) 0xB8;
    }

    public static class ValidationResult {
        private final boolean valid;
        private final URI uri;
        private final String error;

        private ValidationResult(boolean valid, URI uri, String error) {
            this.valid = valid;
            this.uri = uri;
            this.error = error;
        }

        public static ValidationResult success(URI uri) {
            return new ValidationResult(true, uri, null);
        }

        public static ValidationResult failure(String error) {
            return new ValidationResult(false, null, error);
        }

        public boolean isValid() {
            return valid;
        }

        public URI getUri() {
            return uri;
        }

        public String getError() {
            return error;
        }
    }
}
