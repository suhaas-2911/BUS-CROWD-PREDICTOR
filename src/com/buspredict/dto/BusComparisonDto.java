package com.buspredict.dto;

import com.buspredict.model.CrowdLevel;

import java.time.LocalTime;

// One row of the bus comparison table.
public class BusComparisonDto {

    private Long busId;
    private String busNumber;
    private String busModel;
    private LocalTime departureTime;
    private int estimatedCrowdPercentage;
    private int estimatedPassengers;
    private int totalCapacity;
    private int seatingCapacity;
    private int availableSeatsEstimate;
    private int expectedTravelDurationMinutes;
    private CrowdLevel crowdCategory;
    private boolean recommendedSmartPick;
    private String smartPickReason;
    private int crowdSavingsPercentage; // e.g. "Save 38% crowding compared to the peak bus"

    public BusComparisonDto() {}

    public BusComparisonDto(Long busId, String busNumber, String busModel, LocalTime departureTime,
                            int estimatedCrowdPercentage, int estimatedPassengers, int totalCapacity,
                            int seatingCapacity, int availableSeatsEstimate, int expectedTravelDurationMinutes,
                            CrowdLevel crowdCategory, boolean recommendedSmartPick, String smartPickReason,
                            int crowdSavingsPercentage) {
        this.busId = busId;
        this.busNumber = busNumber;
        this.busModel = busModel;
        this.departureTime = departureTime;
        this.estimatedCrowdPercentage = estimatedCrowdPercentage;
        this.estimatedPassengers = estimatedPassengers;
        this.totalCapacity = totalCapacity;
        this.seatingCapacity = seatingCapacity;
        this.availableSeatsEstimate = availableSeatsEstimate;
        this.expectedTravelDurationMinutes = expectedTravelDurationMinutes;
        this.crowdCategory = crowdCategory;
        this.recommendedSmartPick = recommendedSmartPick;
        this.smartPickReason = smartPickReason;
        this.crowdSavingsPercentage = crowdSavingsPercentage;
    }

    // Getters and Setters
    public Long getBusId() { return busId; }
    public void setBusId(Long busId) { this.busId = busId; }

    public String getBusNumber() { return busNumber; }
    public void setBusNumber(String busNumber) { this.busNumber = busNumber; }

    public String getBusModel() { return busModel; }
    public void setBusModel(String busModel) { this.busModel = busModel; }

    public LocalTime getDepartureTime() { return departureTime; }
    public void setDepartureTime(LocalTime departureTime) { this.departureTime = departureTime; }

    public int getEstimatedCrowdPercentage() { return estimatedCrowdPercentage; }
    public void setEstimatedCrowdPercentage(int estimatedCrowdPercentage) { this.estimatedCrowdPercentage = estimatedCrowdPercentage; }

    public int getEstimatedPassengers() { return estimatedPassengers; }
    public void setEstimatedPassengers(int estimatedPassengers) { this.estimatedPassengers = estimatedPassengers; }

    public int getTotalCapacity() { return totalCapacity; }
    public void setTotalCapacity(int totalCapacity) { this.totalCapacity = totalCapacity; }

    public int getSeatingCapacity() { return seatingCapacity; }
    public void setSeatingCapacity(int seatingCapacity) { this.seatingCapacity = seatingCapacity; }

    public int getAvailableSeatsEstimate() { return availableSeatsEstimate; }
    public void setAvailableSeatsEstimate(int availableSeatsEstimate) { this.availableSeatsEstimate = availableSeatsEstimate; }

    public int getExpectedTravelDurationMinutes() { return expectedTravelDurationMinutes; }
    public void setExpectedTravelDurationMinutes(int expectedTravelDurationMinutes) { this.expectedTravelDurationMinutes = expectedTravelDurationMinutes; }

    public CrowdLevel getCrowdCategory() { return crowdCategory; }
    public void setCrowdCategory(CrowdLevel crowdCategory) { this.crowdCategory = crowdCategory; }

    public boolean isRecommendedSmartPick() { return recommendedSmartPick; }
    public void setRecommendedSmartPick(boolean recommendedSmartPick) { this.recommendedSmartPick = recommendedSmartPick; }

    public String getSmartPickReason() { return smartPickReason; }
    public void setSmartPickReason(String smartPickReason) { this.smartPickReason = smartPickReason; }

    public int getCrowdSavingsPercentage() { return crowdSavingsPercentage; }
    public void setCrowdSavingsPercentage(int crowdSavingsPercentage) { this.crowdSavingsPercentage = crowdSavingsPercentage; }
}
