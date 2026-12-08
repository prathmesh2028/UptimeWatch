package com.uptimewatch.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class MonitorRequest {

    @NotBlank(message = "Monitor name is required")
    @Size(min = 2, max = 255, message = "Monitor name must be between 2 and 255 characters")
    private String name;

    @NotBlank(message = "URL is required")
    @Pattern(regexp = "^https?://[\\w\\-]+(\\.[\\w\\-]+)+[/\\w\\-.,@?^=%&:/~+#]*[\\w\\-@?^=%&/~+#]?$", message = "URL must be a valid HTTP or HTTPS URL")
    private String url;

    @Min(value = 60, message = "Check interval must be at least 60 seconds")
    private Integer checkIntervalSeconds = 300;

    @Min(value = 1, message = "Timeout must be at least 1 second")
    @Max(value = 30, message = "Timeout must not exceed 30 seconds")
    private Integer timeoutSeconds = 10;

    @Min(value = 100, message = "Expected status min must be at least 100")
    @Max(value = 599, message = "Expected status min must not exceed 599")
    private Integer expectedStatusMin = 200;

    @Min(value = 100, message = "Expected status max must be at least 100")
    @Max(value = 599, message = "Expected status max must not exceed 599")
    private Integer expectedStatusMax = 399;

    public MonitorRequest() {
    }

    public MonitorRequest(String name, String url) {
        this.name = name;
        this.url = url;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public Integer getCheckIntervalSeconds() {
        return checkIntervalSeconds;
    }

    public void setCheckIntervalSeconds(Integer checkIntervalSeconds) {
        this.checkIntervalSeconds = checkIntervalSeconds;
    }

    public Integer getTimeoutSeconds() {
        return timeoutSeconds;
    }

    public void setTimeoutSeconds(Integer timeoutSeconds) {
        this.timeoutSeconds = timeoutSeconds;
    }

    public Integer getExpectedStatusMin() {
        return expectedStatusMin;
    }

    public void setExpectedStatusMin(Integer expectedStatusMin) {
        this.expectedStatusMin = expectedStatusMin;
    }

    public Integer getExpectedStatusMax() {
        return expectedStatusMax;
    }

    public void setExpectedStatusMax(Integer expectedStatusMax) {
        this.expectedStatusMax = expectedStatusMax;
    }
}
