package com.brewgo.model;

public class Payment {
    private int id;
    private int orderId;
    private String paymentMethod;
    private String paymentStatus;
    private String payherePaymentId;
    private String paidAt;

    public Payment() {}

    public int getId() { return id; }
    public int getOrderId() { return orderId; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getPaymentStatus() { return paymentStatus; }
    public String getPayherePaymentId() { return payherePaymentId; }
    public String getPaidAt() { return paidAt; }

    public void setId(int id) { this.id = id; }
    public void setOrderId(int orderId) { this.orderId = orderId; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    public void setPayherePaymentId(String payherePaymentId) { this.payherePaymentId = payherePaymentId; }
    public void setPaidAt(String paidAt) { this.paidAt = paidAt; }
}

