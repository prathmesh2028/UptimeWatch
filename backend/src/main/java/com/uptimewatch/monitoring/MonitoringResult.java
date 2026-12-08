package com.uptimewatch.monitoring;

import java.time.Instant;
import java.util.Optional;

public class MonitoringResult {
    private final CheckResult result;
    private final long responseTimeMs;
    private final Instant checkedAt;
    private final Integer httpStatusCode;
    private final MonitorErrorCode errorCode;
    private final String errorMessage;

    private MonitoringResult(Builder builder) {
        this.result = builder.result;
        this.responseTimeMs = builder.responseTimeMs;
        this.checkedAt = builder.checkedAt;
        this.httpStatusCode = builder.httpStatusCode;
        this.errorCode = builder.errorCode;
        this.errorMessage = builder.errorMessage;
    }

    public static Builder builder() {
        return new Builder();
    }

    public CheckResult getResult() {
        return result;
    }

    public long getResponseTimeMs() {
        return responseTimeMs;
    }

    public Instant getCheckedAt() {
        return checkedAt;
    }

    public Optional<Integer> getHttpStatusCode() {
        return Optional.ofNullable(httpStatusCode);
    }

    public Optional<MonitorErrorCode> getErrorCode() {
        return Optional.ofNullable(errorCode);
    }

    public Optional<String> getErrorMessage() {
        return Optional.ofNullable(errorMessage);
    }

    public boolean isSuccess() {
        return result == CheckResult.UP;
    }

    public boolean isFailure() {
        return result == CheckResult.DOWN;
    }

    public static class Builder {
        private CheckResult result;
        private long responseTimeMs;
        private Instant checkedAt;
        private Integer httpStatusCode;
        private MonitorErrorCode errorCode;
        private String errorMessage;

        public Builder result(CheckResult result) {
            this.result = result;
            return this;
        }

        public Builder responseTimeMs(long responseTimeMs) {
            this.responseTimeMs = responseTimeMs;
            return this;
        }

        public Builder checkedAt(Instant checkedAt) {
            this.checkedAt = checkedAt;
            return this;
        }

        public Builder httpStatusCode(Integer httpStatusCode) {
            this.httpStatusCode = httpStatusCode;
            return this;
        }

        public Builder errorCode(MonitorErrorCode errorCode) {
            this.errorCode = errorCode;
            return this;
        }

        public Builder errorMessage(String errorMessage) {
            this.errorMessage = errorMessage;
            return this;
        }

        public MonitoringResult build() {
            if (result == null) {
                throw new IllegalStateException("result is required");
            }
            if (checkedAt == null) {
                checkedAt = Instant.now();
            }
            return new MonitoringResult(this);
        }
    }
}
