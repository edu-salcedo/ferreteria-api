package com.ferreteria_edu.ferreteria_api.enun;

public enum OrderStatus {
    PENDING_BUDGET, // Nace cuando guardás un presupuesto grande (> 10 art.)
    CONVERTED_BUDGET, // Cambia a este estado cuando el cliente viene y lo paga
    EXPIRED_BUDGET, // Para la limpieza automática de fin de mes
    FINALIZED_SALE // Para todas las ventas directas o concretadas
}