package com.ferreteria_edu.ferreteria_api.order.dto;

import com.ferreteria_edu.ferreteria_api.enun.OrderType;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface OrderListDTO {

    Long getId();

    Long getOrderNumber();

    BigDecimal getTotalAmount();

    LocalDateTime getCreatedAt();

    OrderType getOrderType();

    String getDocumentType();

    String getPaymentMethod();

    Integer getPosNumber();

    Long getInvoiceNumber();

    Long getItemCount();

    BigDecimal getTotalCost();
}
