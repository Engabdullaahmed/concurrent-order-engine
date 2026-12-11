package com.abdulla.orderengine.model;

public class Order {
    private long OrderId;
    private String ProductId;
    private int Quantity;
    private OrderStatus status;


    public Order(long orderId, String productId, int quantity, OrderStatus status) {
        OrderId = orderId;
        ProductId = productId;
        Quantity = quantity;
        this.status = OrderStatus.PENDING;

    }
    public long getOrderId() {
        return OrderId;
    }

    public void setOrderId(long orderId) {
        OrderId = orderId;
    }

    public String getProductId() {
        return ProductId;
    }

    public void setProductId(String productId) {
        ProductId = productId;
    }

    public int getQuantity() {
        return Quantity;
    }

    public void setQuantity(int quantity) {
        Quantity = quantity;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }



}
