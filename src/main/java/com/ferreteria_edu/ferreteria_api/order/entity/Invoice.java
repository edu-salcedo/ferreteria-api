package com.ferreteria_edu.ferreteria_api.order.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity

@Table(name = "invoices", uniqueConstraints = {
        @UniqueConstraint(name = "uk_invoice_number_type", columnNames = { "invoice_number", "invoice_type" } // 🌟
                                                                                                              // Combinación
                                                                                                              // única
        )
})
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false, unique = true)
    private Order order;

    // 🚀 ASEGÚRATE DE AGREGAR ESTA VARIABLE AQUÍ:
    @Column(name = "pos_number")
    private Integer posNumber;

    @Column(name = "invoice_number", nullable = false, unique = true)
    private Long invoiceNumber;

    @Column(name = "invoice_type")
    private String invoiceType;

    @Column(name = "invoice_amount", nullable = false)
    private BigDecimal invoiceAmount;

    // 🚀 MÉTODOS MANUALES ABAJO DE TODO (Para blindar la compilación):
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public Integer getPosNumber() {
        return posNumber;
    }

    public void setPosNumber(Integer posNumber) {
        this.posNumber = posNumber;
    }

    public Long getInvoiceNumber() {
        return invoiceNumber;
    }

    public void setInvoiceNumber(Long invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }

    public String getInvoiceType() {
        return invoiceType;
    }

    public void setInvoiceType(String invoiceType) {
        this.invoiceType = invoiceType;
    }

    public BigDecimal getInvoiceAmount() {
        return invoiceAmount;
    }

    public void setInvoiceAmount(BigDecimal invoiceAmount) {
        this.invoiceAmount = invoiceAmount;
    }
}
