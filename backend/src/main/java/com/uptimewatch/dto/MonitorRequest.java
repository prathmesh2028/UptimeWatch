package com.uptimewatch.dto;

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
}
