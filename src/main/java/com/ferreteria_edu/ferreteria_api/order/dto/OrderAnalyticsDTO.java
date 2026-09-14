package com.ferreteria_edu.ferreteria_api.order.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class OrderAnalyticsDTO {
    private Long id;
    private BigDecimal totalAmount;
    private LocalDateTime createdAt;
    private Integer quantity;
    private BigDecimal purchasePrice;
    private String productName;
    private BigDecimal finalPrice;

    // CONSTRUCTOR REQUERIDO POR JPQL (Asegúrate de que los tipos coincidan
    // exactamente con tu base de datos)
    public OrderAnalyticsDTO(Long id, BigDecimal totalAmount, LocalDateTime createdAt,
            Integer quantity, BigDecimal purchasePrice, String productName, BigDecimal finalPrice) {
        this.id = id;
        this.totalAmount = totalAmount;
        this.createdAt = createdAt;
        this.quantity = quantity;
        this.purchasePrice = purchasePrice;
        this.productName = productName;
        this.finalPrice = finalPrice;
    }

    // Genera todos los Getters y Setters estándar...
    public Long getId() {
        return id;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public BigDecimal getPurchasePrice() {
        return purchasePrice;
    }

    public String getProductName() {
        return productName;
    }

    public BigDecimal getFinalPrice() {
        return finalPrice;
    }
}
