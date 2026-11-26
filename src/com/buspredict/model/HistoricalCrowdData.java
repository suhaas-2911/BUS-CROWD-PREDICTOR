package com.buspredict.model;

import java.time.DayOfWeek;

// Average occupancy of a route for one weekday and one hour (used as the starting point of a prediction).
public class HistoricalCrowdData {

    private Long id;

    private BusRoute route;

    private DayOfWeek dayOfWeek;

    private int hourOfDay; // 0 to 23

    private boolean holiday = false;

    private String weatherCondition = "CLEAR"; // CLEAR, RAIN, SNOW, STORM

    private int averagePassengerCount;

    private double averageOccupancyPercentage;

    private CrowdLevel crowdLevel;

    private int sampleCount = 30;

    public HistoricalCrowdData() {}

    public HistoricalCrowdData(BusRoute route, DayOfWeek dayOfWeek, int hourOfDay,
                               boolean holiday, String weatherCondition,
                               int averagePassengerCount, double averageOccupancyPercentage,
                               CrowdLevel crowdLevel, int sampleCount) {
        this.route = route;
        this.dayOfWeek = dayOfWeek;
        this.hourOfDay = hourOfDay;
        this.holiday = holiday;
        this.weatherCondition = weatherCondition;
        this.averagePassengerCount = averagePassengerCount;
        this.averageOccupancyPercentage = averageOccupancyPercentage;
        this.crowdLevel = crowdLevel;
        this.sampleCount = sampleCount;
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

    public DayOfWeek getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(DayOfWeek dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public int getHourOfDay() {
        return hourOfDay;
    }

    public void setHourOfDay(int hourOfDay) {
        this.hourOfDay = hourOfDay;
    }

    public boolean isHoliday() {
        return holiday;
    }

    public void setHoliday(boolean holiday) {
        this.holiday = holiday;
    }

    public String getWeatherCondition() {
        return weatherCondition;
    }

    public void setWeatherCondition(String weatherCondition) {
        this.weatherCondition = weatherCondition;
    }

    public int getAveragePassengerCount() {
        return averagePassengerCount;
    }

    public void setAveragePassengerCount(int averagePassengerCount) {
        this.averagePassengerCount = averagePassengerCount;
    }

    public double getAverageOccupancyPercentage() {
        return averageOccupancyPercentage;
    }

    public void setAverageOccupancyPercentage(double averageOccupancyPercentage) {
        this.averageOccupancyPercentage = averageOccupancyPercentage;
    }

    public CrowdLevel getCrowdLevel() {
        return crowdLevel;
    }

    public void setCrowdLevel(CrowdLevel crowdLevel) {
        this.crowdLevel = crowdLevel;
    }

    public int getSampleCount() {
        return sampleCount;
    }

    public void setSampleCount(int sampleCount) {
        this.sampleCount = sampleCount;
    }
}
