package com.brewgo.model;

/** Delivery assignment / live-tracking record (maps to delivery table). */
public class TrackingLocation {
    private int id;
    private int orderId;
    private int riderId;
    private String riderName;
    private String riderPhone;
    private String vehicleNumber;
    private double latitude;
    private double longitude;
    private String deliveryStatus;

    public TrackingLocation() {}

    public int getId() { return id; }
    public int getOrderId() { return orderId; }
    public int getRiderId() { return riderId; }
    public String getRiderName() { return riderName; }
    public String getRiderPhone() { return riderPhone; }
    public String getVehicleNumber() { return vehicleNumber; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public String getDeliveryStatus() { return deliveryStatus; }

    public void setId(int id) { this.id = id; }
    public void setOrderId(int orderId) { this.orderId = orderId; }
    public void setRiderId(int riderId) { this.riderId = riderId; }
    public void setRiderName(String riderName) { this.riderName = riderName; }
    public void setRiderPhone(String riderPhone) { this.riderPhone = riderPhone; }
    public void setVehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    public void setDeliveryStatus(String deliveryStatus) { this.deliveryStatus = deliveryStatus; }
}

