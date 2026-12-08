package com.uptimewatch.monitoring;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class WebsiteHealthChecker {

    private static final Logger logger = LoggerFactory.getLogger(WebsiteHealthChecker.class);

    private final HttpMonitoringClient httpMonitoringClient;

    public WebsiteHealthChecker(HttpMonitoringClient httpMonitoringClient) {
        this.httpMonitoringClient = httpMonitoringClient;
    }

    public MonitoringResult checkWebsite(String url, int timeoutSeconds, int expectedStatusMin, int expectedStatusMax) {
        logger.debug("Performing health check for: {}", url);
        return httpMonitoringClient.checkUrl(url, timeoutSeconds, expectedStatusMin, expectedStatusMax);
    }
}
