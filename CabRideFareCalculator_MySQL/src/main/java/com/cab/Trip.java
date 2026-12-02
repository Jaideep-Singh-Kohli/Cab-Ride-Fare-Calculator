package com.cab;

public class Trip {
    private int tripId;
    private int customerId;
    private int driverId;
    private String pickup;
    private String destination;
    private double distance;
    private double fare;
    private String status;

    public Trip(int tripId, int customerId, int driverId, String pickup,
                String destination, double distance, double fare, String status) {
        this.tripId = tripId;
        this.customerId = customerId;
        this.driverId = driverId;
        this.pickup = pickup;
        this.destination = destination;
        this.distance = distance;
        this.fare = fare;
        this.status = status;
    }

    public int getTripId() { return tripId; }
    public int getCustomerId() { return customerId; }
    public int getDriverId() { return driverId; }
    public String getPickup() { return pickup; }
    public String getDestination() { return destination; }
    public double getDistance() { return distance; }
    public double getFare() { return fare; }
    public String getStatus() { return status; }
}
