package com.buspredict.model;

import java.time.LocalDateTime;

// A saved prediction, shown later in the admin analytics page.
public class PredictionRecord {

    private Long id;

    private BusRoute route;

    private LocalDateTime queriedAt;

    private LocalDateTime targetDepartureTime;

    private String originStop;

    private String destinationStop;

    private int predictedPassengers;

    private int totalCapacity;

    private double occupancyPercentage;

    private CrowdLevel predictedCrowdLevel;

    private double confidenceScore;

    private String contributingFactors;

    private String selectedBusNumber;

    public PredictionRecord() {}

    public PredictionRecord(BusRoute route, LocalDateTime queriedAt, LocalDateTime targetDepartureTime,
                            String originStop, String destinationStop, int predictedPassengers,
                            int totalCapacity, double occupancyPercentage, CrowdLevel predictedCrowdLevel,
                            double confidenceScore, String contributingFactors, String selectedBusNumber) {
        this.route = route;
        this.queriedAt = queriedAt;
        this.targetDepartureTime = targetDepartureTime;
        this.originStop = originStop;
        this.destinationStop = destinationStop;
        this.predictedPassengers = predictedPassengers;
        this.totalCapacity = totalCapacity;
        this.occupancyPercentage = occupancyPercentage;
        this.predictedCrowdLevel = predictedCrowdLevel;
        this.confidenceScore = confidenceScore;
        this.contributingFactors = contributingFactors;
        this.selectedBusNumber = selectedBusNumber;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BusRoute getRoute() {
        return route;
    }

    public void setRoute(BusRoute route) {
        this.route = route;
    }

    public LocalDateTime getQueriedAt() {
        return queriedAt;
    }

    public void setQueriedAt(LocalDateTime queriedAt) {
        this.queriedAt = queriedAt;
    }

    public LocalDateTime getTargetDepartureTime() {
        return targetDepartureTime;
    }

    public void setTargetDepartureTime(LocalDateTime targetDepartureTime) {
        this.targetDepartureTime = targetDepartureTime;
    }

    public String getOriginStop() {
        return originStop;
    }

    public void setOriginStop(String originStop) {
        this.originStop = originStop;
    }

    public String getDestinationStop() {
        return destinationStop;
    }

    public void setDestinationStop(String destinationStop) {
        this.destinationStop = destinationStop;
    }

    public int getPredictedPassengers() {
        return predictedPassengers;
    }

    public void setPredictedPassengers(int predictedPassengers) {
        this.predictedPassengers = predictedPassengers;
    }

    public int getTotalCapacity() {
        return totalCapacity;
    }

    public void setTotalCapacity(int totalCapacity) {
        this.totalCapacity = totalCapacity;
    }

    public double getOccupancyPercentage() {
        return occupancyPercentage;
    }

    public void setOccupancyPercentage(double occupancyPercentage) {
        this.occupancyPercentage = occupancyPercentage;
    }

    public CrowdLevel getPredictedCrowdLevel() {
        return predictedCrowdLevel;
    }

    public void setPredictedCrowdLevel(CrowdLevel predictedCrowdLevel) {
        this.predictedCrowdLevel = predictedCrowdLevel;
    }

    public double getConfidenceScore() {
        return confidenceScore;
    }

    public void setConfidenceScore(double confidenceScore) {
        this.confidenceScore = confidenceScore;
    }

    public String getContributingFactors() {
        return contributingFactors;
    }

    public void setContributingFactors(String contributingFactors) {
        this.contributingFactors = contributingFactors;
    }

    public String getSelectedBusNumber() {
        return selectedBusNumber;
    }

    public void setSelectedBusNumber(String selectedBusNumber) {
        this.selectedBusNumber = selectedBusNumber;
    }
}
