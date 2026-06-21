package com.ecommerce.orderservice.event;

import java.io.Serializable;

public class OrderPlacedEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long orderId;
    private String productSku;
    private Integer quantity;

    public OrderPlacedEvent() {}

    public OrderPlacedEvent(Long orderId, String productSku, Integer quantity) {
        this.orderId = orderId;
        this.productSku = productSku;
        this.quantity = quantity;
    }

    // Getters and Setters
    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getProductSku() {
        return productSku;
    }

    public void setProductSku(String productSku) {
        this.productSku = productSku;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    @Override
    public String toString() {
        return "OrderPlacedEvent{" +
                "orderId=" + orderId +
                ", productSku='" + productSku + '\'' +
                ", quantity=" + quantity +
                '}';
    }
}
