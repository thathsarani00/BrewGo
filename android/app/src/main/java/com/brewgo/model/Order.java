package com.brewgo.model;

import java.io.Serializable;
import java.util.List;

public class Order implements Serializable {
    private int id;
    private String userId;
    private double totalAmount;
    private String paymentMethod;
    private String paymentStatus;
    private String orderStatus;
    private String deliveryType;
    private String deliveryAddress;
    private String createdAt;
    private List<OrderItem> items;

    public Order() {}

    public Order(String userId, double totalAmount, String paymentMethod,
                 String deliveryType, String deliveryAddress, List<OrderItem> items) {
        this.userId = userId;
        this.totalAmount = totalAmount;
        this.paymentMethod = paymentMethod;
        this.deliveryType = deliveryType;
        this.deliveryAddress = deliveryAddress;
        this.items = items;
    }

    public int getId() { return id; }
    public String getUserId() { return userId; }
    public double getTotalAmount() { return totalAmount; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getPaymentStatus() { return paymentStatus; }
    public String getOrderStatus() { return orderStatus; }
    public String getDeliveryType() { return deliveryType; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public String getCreatedAt() { return createdAt; }
    public List<OrderItem> getItems() { return items; }

    public void setId(int id) { this.id = id; }
    public void setUserId(String userId) { this.userId = userId; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }
    public void setDeliveryType(String deliveryType) { this.deliveryType = deliveryType; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public void setItems(List<OrderItem> items) { this.items = items; }
}
