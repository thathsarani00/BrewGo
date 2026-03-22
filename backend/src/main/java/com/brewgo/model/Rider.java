package com.brewgo.model;

public class Rider {
    private int id;
    private String riderName;
    private String currentStatus;
    private String vehicleNumber;
    private String phone;
    private int userId;

    public Rider() {}

    public int getId() { return id; }
    public String getRiderName() { return riderName; }
    public String getCurrentStatus() { return currentStatus; }
    public String getVehicleNumber() { return vehicleNumber; }
    public String getPhone() { return phone; }
    public int getUserId() { return userId; }

    public void setId(int id) { this.id = id; }
    public void setRiderName(String riderName) { this.riderName = riderName; }
    public void setCurrentStatus(String currentStatus) { this.currentStatus = currentStatus; }
    public void setVehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setUserId(int userId) { this.userId = userId; }
}
