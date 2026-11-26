package com.buspredict.model;

import java.util.ArrayList;
import java.util.List;

// A bus of the fleet: number, model, route, seats, standing room, driver.
public class Bus {

    private Long id;

    private String busNumber; // e.g., "AP-16-4201", "EXP-108"

    private String model; // e.g. "APSRTC Express", "Mercedes Citaro G"

    private BusRoute route;

    private int seatingCapacity = 48;

    private int standingCapacity = 30;

    private boolean airConditioned = true;

    private boolean wheelchairAccessible = true;

    private String status = "IN_SERVICE"; // IN_SERVICE, MAINTENANCE, DEPOT

    private String driverName;

    private List<PassengerTelemetry> telemetryRecords = new ArrayList<>();

    public Bus() {}

    public Bus(String busNumber, String model, BusRoute route, int seatingCapacity,
               int standingCapacity, boolean airConditioned, boolean wheelchairAccessible, String status, String driverName) {
        this.busNumber = busNumber;
        this.model = model;
        this.route = route;
        this.seatingCapacity = seatingCapacity;
        this.standingCapacity = standingCapacity;
        this.airConditioned = airConditioned;
        this.wheelchairAccessible = wheelchairAccessible;
        this.status = status;
        this.driverName = driverName;
    }

    public int getTotalCapacity() {
        return seatingCapacity + standingCapacity;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBusNumber() {
        return busNumber;
    }

    public void setBusNumber(String busNumber) {
        this.busNumber = busNumber;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public BusRoute getRoute() {
        return route;
    }

    public void setRoute(BusRoute route) {
        this.route = route;
    }

    public int getSeatingCapacity() {
        return seatingCapacity;
    }

    public void setSeatingCapacity(int seatingCapacity) {
        this.seatingCapacity = seatingCapacity;
    }

    public int getStandingCapacity() {
        return standingCapacity;
    }

    public void setStandingCapacity(int standingCapacity) {
        this.standingCapacity = standingCapacity;
    }

    public boolean isAirConditioned() {
        return airConditioned;
    }

    public void setAirConditioned(boolean airConditioned) {
        this.airConditioned = airConditioned;
    }

    public boolean isWheelchairAccessible() {
        return wheelchairAccessible;
    }

    public void setWheelchairAccessible(boolean wheelchairAccessible) {
        this.wheelchairAccessible = wheelchairAccessible;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDriverName() {
        return driverName;
    }

    public void setDriverName(String driverName) {
        this.driverName = driverName;
    }

    public List<PassengerTelemetry> getTelemetryRecords() {
        return telemetryRecords;
    }

    public void setTelemetryRecords(List<PassengerTelemetry> telemetryRecords) {
        this.telemetryRecords = telemetryRecords;
    }
}
