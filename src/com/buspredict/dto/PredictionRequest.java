package com.buspredict.dto;

import java.time.LocalDate;
import java.time.LocalTime;

// The values the passenger enters in the prediction form.
public class PredictionRequest {

    private Long routeId;
    private String origin;
    private String destination;

    private LocalDate travelDate = LocalDate.now();

    private LocalTime travelTime = LocalTime.now();

    private String weatherCondition = "CLEAR"; // CLEAR, RAIN, STORM, SNOW
    private boolean holiday = false;
    private Long selectedBusId;

    public PredictionRequest() {
        this.travelDate = LocalDate.now();
        this.travelTime = LocalTime.now();
    }

    // Getters and Setters
    public Long getRouteId() {
        return routeId;
    }

    public void setRouteId(Long routeId) {
        this.routeId = routeId;
    }

    public String getOrigin() {
        return origin;
    }

    public void setOrigin(String origin) {
        this.origin = origin;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public LocalDate getTravelDate() {
        return travelDate;
    }

    public void setTravelDate(LocalDate travelDate) {
        this.travelDate = travelDate;
    }

    public LocalTime getTravelTime() {
        return travelTime;
    }

    public void setTravelTime(LocalTime travelTime) {
        this.travelTime = travelTime;
    }

    public String getWeatherCondition() {
        return weatherCondition;
    }

    public void setWeatherCondition(String weatherCondition) {
        this.weatherCondition = weatherCondition;
    }

    public boolean isHoliday() {
        return holiday;
    }

    public void setHoliday(boolean holiday) {
        this.holiday = holiday;
    }

    public Long getSelectedBusId() {
        return selectedBusId;
    }

    public void setSelectedBusId(Long selectedBusId) {
        this.selectedBusId = selectedBusId;
    }
}
