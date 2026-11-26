package com.buspredict.dto;

import com.buspredict.model.CrowdLevel;
import com.buspredict.model.PassengerTelemetry;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// The answer of the prediction engine, shown on the Predict page.
public class PredictionResult {

    private Long routeId;
    private String routeNumber;
    private String routeName;
    private String origin;
    private String destination;

    private String busNumber;
    private String busModel;
    private LocalDateTime targetDateTime;

    private int predictedPassengers;
    private int seatingCapacity;
    private int standingCapacity;
    private int totalCapacity;

    private double occupancyPercentage;
    private int availableSeats;
    private int availableStanding;

    private CrowdLevel crowdLevel;
    private double confidenceScore; // e.g. 0.94 (94%)

    private boolean liveTelemetryAvailable;
    private PassengerTelemetry latestLiveTelemetry;

    private List<HourlyPoint> hourlyTrend = new ArrayList<>();
    private List<StopCrowdPoint> stopProgression = new ArrayList<>();
    private List<String> contributingFactors = new ArrayList<>();
    private Map<String, Object> algorithmBreakdown;

    public static class HourlyPoint {
        private int hour;
        private String timeLabel; // e.g. "08:00"
        private int occupancy;
        private String crowdLevel;

        public HourlyPoint() {}

        public HourlyPoint(int hour, String timeLabel, int occupancy, String crowdLevel) {
            this.hour = hour;
            this.timeLabel = timeLabel;
            this.occupancy = occupancy;
            this.crowdLevel = crowdLevel;
        }

        public int getHour() { return hour; }
        public String getTimeLabel() { return timeLabel; }
        public int getOccupancy() { return occupancy; }
        public String getCrowdLevel() { return crowdLevel; }
    }

    public static class StopCrowdPoint {
        private String stopName;
        private int sequence;
        private int expectedPassengers;
        private int occupancy;
        private String crowdCategory;

        public StopCrowdPoint() {}

        public StopCrowdPoint(String stopName, int sequence, int expectedPassengers, int occupancy, String crowdCategory) {
            this.stopName = stopName;
            this.sequence = sequence;
            this.expectedPassengers = expectedPassengers;
            this.occupancy = occupancy;
            this.crowdCategory = crowdCategory;
        }

        public String getStopName() { return stopName; }
        public int getSequence() { return sequence; }
        public int getExpectedPassengers() { return expectedPassengers; }
        public int getOccupancy() { return occupancy; }
        public String getCrowdCategory() { return crowdCategory; }
    }

    public PredictionResult() {}

    // Getters and Setters
    public Long getRouteId() { return routeId; }
    public void setRouteId(Long routeId) { this.routeId = routeId; }

    public String getRouteNumber() { return routeNumber; }
    public void setRouteNumber(String routeNumber) { this.routeNumber = routeNumber; }

    public String getRouteName() { return routeName; }
    public void setRouteName(String routeName) { this.routeName = routeName; }

    public String getOrigin() { return origin; }
    public void setOrigin(String origin) { this.origin = origin; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public String getBusNumber() { return busNumber; }
    public void setBusNumber(String busNumber) { this.busNumber = busNumber; }

    public String getBusModel() { return busModel; }
    public void setBusModel(String busModel) { this.busModel = busModel; }

    public LocalDateTime getTargetDateTime() { return targetDateTime; }
    public void setTargetDateTime(LocalDateTime targetDateTime) { this.targetDateTime = targetDateTime; }

    public int getPredictedPassengers() { return predictedPassengers; }
    public void setPredictedPassengers(int predictedPassengers) { this.predictedPassengers = predictedPassengers; }

    public int getSeatingCapacity() { return seatingCapacity; }
    public void setSeatingCapacity(int seatingCapacity) { this.seatingCapacity = seatingCapacity; }

    public int getStandingCapacity() { return standingCapacity; }
    public void setStandingCapacity(int standingCapacity) { this.standingCapacity = standingCapacity; }

    public int getTotalCapacity() { return totalCapacity; }
    public void setTotalCapacity(int totalCapacity) { this.totalCapacity = totalCapacity; }

    public double getOccupancyPercentage() { return occupancyPercentage; }
    public void setOccupancyPercentage(double occupancyPercentage) { this.occupancyPercentage = occupancyPercentage; }

    public int getAvailableSeats() { return availableSeats; }
    public void setAvailableSeats(int availableSeats) { this.availableSeats = availableSeats; }

    public int getAvailableStanding() { return availableStanding; }
    public void setAvailableStanding(int availableStanding) { this.availableStanding = availableStanding; }

    public CrowdLevel getCrowdLevel() { return crowdLevel; }
    public void setCrowdLevel(CrowdLevel crowdLevel) { this.crowdLevel = crowdLevel; }

    public double getConfidenceScore() { return confidenceScore; }
    public void setConfidenceScore(double confidenceScore) { this.confidenceScore = confidenceScore; }

    public boolean isLiveTelemetryAvailable() { return liveTelemetryAvailable; }
    public void setLiveTelemetryAvailable(boolean liveTelemetryAvailable) { this.liveTelemetryAvailable = liveTelemetryAvailable; }

    public PassengerTelemetry getLatestLiveTelemetry() { return latestLiveTelemetry; }
    public void setLatestLiveTelemetry(PassengerTelemetry latestLiveTelemetry) { this.latestLiveTelemetry = latestLiveTelemetry; }

    public List<HourlyPoint> getHourlyTrend() { return hourlyTrend; }
    public void setHourlyTrend(List<HourlyPoint> hourlyTrend) { this.hourlyTrend = hourlyTrend; }

    public List<StopCrowdPoint> getStopProgression() { return stopProgression; }
    public void setStopProgression(List<StopCrowdPoint> stopProgression) { this.stopProgression = stopProgression; }

    public List<String> getContributingFactors() { return contributingFactors; }
    public void setContributingFactors(List<String> contributingFactors) { this.contributingFactors = contributingFactors; }

    public Map<String, Object> getAlgorithmBreakdown() { return algorithmBreakdown; }
    public void setAlgorithmBreakdown(Map<String, Object> algorithmBreakdown) { this.algorithmBreakdown = algorithmBreakdown; }
}
