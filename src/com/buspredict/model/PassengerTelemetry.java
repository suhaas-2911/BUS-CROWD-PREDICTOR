package com.buspredict.model;

import java.time.LocalDateTime;

// One passenger-count reading sent by a bus sensor (or entered by the admin).
public class PassengerTelemetry {

    public enum TelemetrySource {
        LIVE_IOT_SENSOR("Live On-board APC Sensor", true),
        SIMULATED_DEMO_FEED("Simulated Demonstration Stream", false),
        MANUAL_DISPATCH_LOG("Manual Dispatcher Report", false);

        private final String displayName;
        private final boolean realTimeLive;

        TelemetrySource(String displayName, boolean realTimeLive) {
            this.displayName = displayName;
            this.realTimeLive = realTimeLive;
        }

        public String getDisplayName() {
            return displayName;
        }

        public boolean isRealTimeLive() {
            return realTimeLive;
        }
    }

    private Long id;

    private Bus bus;

    private LocalDateTime timestamp;

    private int passengerCount;

    private double occupancyPercentage;

    private CrowdLevel crowdLevel;

    private TelemetrySource telemetrySource = TelemetrySource.LIVE_IOT_SENSOR;

    private boolean liveSensor = true;

    private double sensorConfidence = 0.95;

    private String currentStopName;

    public PassengerTelemetry() {}

    public PassengerTelemetry(Bus bus, LocalDateTime timestamp, int passengerCount,
                              double occupancyPercentage, CrowdLevel crowdLevel,
                              TelemetrySource telemetrySource, String currentStopName) {
        this.bus = bus;
        this.timestamp = timestamp;
        this.passengerCount = passengerCount;
        this.occupancyPercentage = occupancyPercentage;
        this.crowdLevel = crowdLevel;
        this.telemetrySource = telemetrySource;
        this.liveSensor = telemetrySource.isRealTimeLive();
        this.currentStopName = currentStopName;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Bus getBus() {
        return bus;
    }

    public void setBus(Bus bus) {
        this.bus = bus;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public int getPassengerCount() {
        return passengerCount;
    }

    public void setPassengerCount(int passengerCount) {
        this.passengerCount = passengerCount;
    }

    public double getOccupancyPercentage() {
        return occupancyPercentage;
    }

    public void setOccupancyPercentage(double occupancyPercentage) {
        this.occupancyPercentage = occupancyPercentage;
    }

    public CrowdLevel getCrowdLevel() {
        return crowdLevel;
    }

    public void setCrowdLevel(CrowdLevel crowdLevel) {
        this.crowdLevel = crowdLevel;
    }

    public TelemetrySource getTelemetrySource() {
        return telemetrySource;
    }

    public void setTelemetrySource(TelemetrySource telemetrySource) {
        this.telemetrySource = telemetrySource;
        this.liveSensor = telemetrySource != null && telemetrySource.isRealTimeLive();
    }

    public boolean isLiveSensor() {
        return liveSensor;
    }

    public void setLiveSensor(boolean liveSensor) {
        this.liveSensor = liveSensor;
    }

    public double getSensorConfidence() {
        return sensorConfidence;
    }

    public void setSensorConfidence(double sensorConfidence) {
        this.sensorConfidence = sensorConfidence;
    }

    public String getCurrentStopName() {
        return currentStopName;
    }

    public void setCurrentStopName(String currentStopName) {
        this.currentStopName = currentStopName;
    }
}
