package com.cab;

public class Driver {
    private int driverId;
    private String name;
    private String cabNumber;

    public Driver(int driverId, String name, String cabNumber) {
        this.driverId = driverId;
        this.name = name;
        this.cabNumber = cabNumber;
    }

    public int getDriverId() { return driverId; }
    public String getName() { return name; }
    public String getCabNumber() { return cabNumber; }
}
