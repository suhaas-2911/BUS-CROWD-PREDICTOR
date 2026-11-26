package com.buspredict.dto;

// The numbers shown in the statistics strip of the home page.
public class RouteStatisticsDto {

    private long totalRoutes;
    private long activeBuses;
    private long totalPredictionsServed;
    private int averageNetworkCrowdPercentage;
    private long liveTelemetrySensorsOnline;
    private int peakHourCrowdAverage;
    private String topCongestedRoute;
    private String leastCongestedRoute;

    public RouteStatisticsDto() {}

    public RouteStatisticsDto(long totalRoutes, long activeBuses, long totalPredictionsServed,
                              int averageNetworkCrowdPercentage, long liveTelemetrySensorsOnline,
                              int peakHourCrowdAverage, String topCongestedRoute, String leastCongestedRoute) {
        this.totalRoutes = totalRoutes;
        this.activeBuses = activeBuses;
        this.totalPredictionsServed = totalPredictionsServed;
        this.averageNetworkCrowdPercentage = averageNetworkCrowdPercentage;
        this.liveTelemetrySensorsOnline = liveTelemetrySensorsOnline;
        this.peakHourCrowdAverage = peakHourCrowdAverage;
        this.topCongestedRoute = topCongestedRoute;
        this.leastCongestedRoute = leastCongestedRoute;
    }

    // Getters and Setters
    public long getTotalRoutes() { return totalRoutes; }
    public void setTotalRoutes(long totalRoutes) { this.totalRoutes = totalRoutes; }

    public long getActiveBuses() { return activeBuses; }
    public void setActiveBuses(long activeBuses) { this.activeBuses = activeBuses; }

    public long getTotalPredictionsServed() { return totalPredictionsServed; }
    public void setTotalPredictionsServed(long totalPredictionsServed) { this.totalPredictionsServed = totalPredictionsServed; }

    public int getAverageNetworkCrowdPercentage() { return averageNetworkCrowdPercentage; }
    public void setAverageNetworkCrowdPercentage(int averageNetworkCrowdPercentage) { this.averageNetworkCrowdPercentage = averageNetworkCrowdPercentage; }

    public long getLiveTelemetrySensorsOnline() { return liveTelemetrySensorsOnline; }
    public void setLiveTelemetrySensorsOnline(long liveTelemetrySensorsOnline) { this.liveTelemetrySensorsOnline = liveTelemetrySensorsOnline; }

    public int getPeakHourCrowdAverage() { return peakHourCrowdAverage; }
    public void setPeakHourCrowdAverage(int peakHourCrowdAverage) { this.peakHourCrowdAverage = peakHourCrowdAverage; }

    public String getTopCongestedRoute() { return topCongestedRoute; }
    public void setTopCongestedRoute(String topCongestedRoute) { this.topCongestedRoute = topCongestedRoute; }

    public String getLeastCongestedRoute() { return leastCongestedRoute; }
    public void setLeastCongestedRoute(String leastCongestedRoute) { this.leastCongestedRoute = leastCongestedRoute; }
}
