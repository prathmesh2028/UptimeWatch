package com.uptimewatch.monitoring;

import com.uptimewatch.entity.Monitor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class MonitorExecutionService {

    private static final Logger logger = LoggerFactory.getLogger(MonitorExecutionService.class);

    private final WebsiteHealthChecker websiteHealthChecker;

    public MonitorExecutionService(WebsiteHealthChecker websiteHealthChecker) {
        this.websiteHealthChecker = websiteHealthChecker;
    }

    public MonitoringResult executeCheck(Monitor monitor) {
        logger.debug("Executing check for monitor: {}", monitor.getId());

        try {
            return websiteHealthChecker.checkWebsite(
                    monitor.getUrl(),
                    monitor.getTimeoutSeconds(),
                    monitor.getExpectedStatusMin(),
                    monitor.getExpectedStatusMax()
            );
        } catch (Exception e) {
            logger.error("Unexpected error during health check for monitor: {}", monitor.getId(), e);
            return MonitoringResult.builder()
                    .result(CheckResult.DOWN)
                    .errorCode(MonitorErrorCode.UNKNOWN_ERROR)
                    .errorMessage("Unexpected error: " + e.getMessage())
                    .checkedAt(java.time.Instant.now())
                    .build();
        }
    }

    public UUID generateCheckRunId() {
        return UUID.randomUUID();
    }
}
