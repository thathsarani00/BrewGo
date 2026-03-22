package com.brewgo.model;

import java.util.List;

public class Order {
    private int id;
    private int userId;           // users.user_id (INT FK)
    private double totalAmount;
    private String paymentMethod; // from payments JOIN
    private String paymentStatus; // from payments JOIN
    private String orderStatus;   // from orders.status
    private String deliveryType;  // from orders.order_type
    private String deliveryAddress; // retained for client compat (null in new schema)
    private String createdAt;
    private List<OrderItem> items;

    public Order() {}

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public double getTotalAmount() { return totalAmount; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getPaymentStatus() { return paymentStatus; }
    public String getOrderStatus() { return orderStatus; }
    public String getDeliveryType() { return deliveryType; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public String getCreatedAt() { return createdAt; }
    public List<OrderItem> getItems() { return items; }

    public void setId(int id) { this.id = id; }
    public void setUserId(int userId) { this.userId = userId; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }
    public void setDeliveryType(String deliveryType) { this.deliveryType = deliveryType; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public void setItems(List<OrderItem> items) { this.items = items; }
}
