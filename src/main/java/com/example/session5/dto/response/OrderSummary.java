package com.example.session5.dto.response;

import java.math.BigDecimal;

public class OrderSummary {
    private String orderCode;
    private String customerName;
    private BigDecimal totalPrice;

    public OrderSummary() {
    }

    public OrderSummary(String orderCode, String customerName, BigDecimal totalPrice) {
        this.orderCode = orderCode;
        this.customerName = customerName;
        this.totalPrice = totalPrice;
    }

    // Getters and Setters
    public String getOrderCode() { return orderCode; }
    public void setOrderCode(String orderCode) { this.orderCode = orderCode; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }
}
