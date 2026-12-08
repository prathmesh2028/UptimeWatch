package com.uptimewatch.dto;

public class DashboardSummaryResponse {

    private int totalMonitors;
    private Double overallUptimePercentage;
    private Double averageResponseTimeMs;
    private Integer activeIncidents;

    public DashboardSummaryResponse() {
    }

    public DashboardSummaryResponse(int totalMonitors, Double overallUptimePercentage,
                                    Double averageResponseTimeMs, Integer activeIncidents) {
        this.totalMonitors = totalMonitors;
        this.overallUptimePercentage = overallUptimePercentage;
        this.averageResponseTimeMs = averageResponseTimeMs;
        this.activeIncidents = activeIncidents;
    }

    public int getTotalMonitors() {
        return totalMonitors;
    }

    public void setTotalMonitors(int totalMonitors) {
        this.totalMonitors = totalMonitors;
    }

    public Double getOverallUptimePercentage() {
        return overallUptimePercentage;
    }

    public void setOverallUptimePercentage(Double overallUptimePercentage) {
        this.overallUptimePercentage = overallUptimePercentage;
    }

    public Double getAverageResponseTimeMs() {
        return averageResponseTimeMs;
    }

    public void setAverageResponseTimeMs(Double averageResponseTimeMs) {
        this.averageResponseTimeMs = averageResponseTimeMs;
    }

    public Integer getActiveIncidents() {
        return activeIncidents;
    }

    public void setActiveIncidents(Integer activeIncidents) {
        this.activeIncidents = activeIncidents;
    }
}
