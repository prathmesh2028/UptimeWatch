package com.uptimewatch.dto;

public class DashboardSummaryResponse {

    private int totalMonitors;
    private int upMonitors;
    private int downMonitors;
    private int pendingMonitors;
    private int pausedMonitors;
    private Double overallUptimePercentage;
    private Double averageResponseTimeMs;
    private Integer activeIncidents;
    private String uptimePeriod;
    private String responseTimePeriod;

    public DashboardSummaryResponse() {
    }

    public DashboardSummaryResponse(int totalMonitors, int upMonitors, int downMonitors,
                                    int pendingMonitors, int pausedMonitors,
                                    Double overallUptimePercentage, Double averageResponseTimeMs,
                                    Integer activeIncidents, String uptimePeriod, String responseTimePeriod) {
        this.totalMonitors = totalMonitors;
        this.upMonitors = upMonitors;
        this.downMonitors = downMonitors;
        this.pendingMonitors = pendingMonitors;
        this.pausedMonitors = pausedMonitors;
        this.overallUptimePercentage = overallUptimePercentage;
        this.averageResponseTimeMs = averageResponseTimeMs;
        this.activeIncidents = activeIncidents;
        this.uptimePeriod = uptimePeriod;
        this.responseTimePeriod = responseTimePeriod;
    }

    public int getTotalMonitors() {
        return totalMonitors;
    }

    public void setTotalMonitors(int totalMonitors) {
        this.totalMonitors = totalMonitors;
    }

    public int getUpMonitors() {
        return upMonitors;
    }

    public void setUpMonitors(int upMonitors) {
        this.upMonitors = upMonitors;
    }

    public int getDownMonitors() {
        return downMonitors;
    }

    public void setDownMonitors(int downMonitors) {
        this.downMonitors = downMonitors;
    }

    public int getPendingMonitors() {
        return pendingMonitors;
    }

    public void setPendingMonitors(int pendingMonitors) {
        this.pendingMonitors = pendingMonitors;
    }

    public int getPausedMonitors() {
        return pausedMonitors;
    }

    public void setPausedMonitors(int pausedMonitors) {
        this.pausedMonitors = pausedMonitors;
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

    public String getUptimePeriod() {
        return uptimePeriod;
    }

    public void setUptimePeriod(String uptimePeriod) {
        this.uptimePeriod = uptimePeriod;
    }

    public String getResponseTimePeriod() {
        return responseTimePeriod;
    }

    public void setResponseTimePeriod(String responseTimePeriod) {
        this.responseTimePeriod = responseTimePeriod;
    }
}
