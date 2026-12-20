package com.ferreteria_edu.ferreteria_api.order.repository;

import com.ferreteria_edu.ferreteria_api.enun.OrderType;
import com.ferreteria_edu.ferreteria_api.order.dto.OrderAnalyticsDTO;
import com.ferreteria_edu.ferreteria_api.order.dto.OrderListDTO;
import com.ferreteria_edu.ferreteria_api.order.entity.Order;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    @EntityGraph(attributePaths = { "items", "items.variant", "items.variant.product", "invoice" })
    @Query("SELECT DISTINCT o FROM Order o")
    List<Order> findAllWithItems();

    Optional<Order> findFirstByOrderByIdDesc();

    @EntityGraph(attributePaths = { "items", "items.variant", "items.variant.product", "invoice" })
    List<Order> findByOrderType(OrderType orderType);

    @Query("SELECT COALESCE(MAX(o.orderNumber), 0) " +
            "FROM Order o WHERE o.orderType = 'SALE'")
    Long findLastGlobalOrderNumber();

    // ============================================================
    // ANALYTICS - TODO EL HISTORIAL
    // ============================================================

    @Query("""
            SELECT o.id AS id,
                o.orderNumber AS orderNumber,
                o.totalAmount AS totalAmount,
                o.createdAt AS createdAt,
                o.orderType AS orderType,
                o.documentType AS documentType,
                o.paymentMethod AS paymentMethod,
                o.invoiceNumber AS invoiceNumber,
                COUNT(i.id) AS itemCount,
                COALESCE(SUM(i.purchasePrice * i.quantity), 0) AS totalCost
            FROM Order o
            LEFT JOIN o.items i
            WHERE o.orderType='SALE'
            GROUP BY o.id, o.orderNumber, o.totalAmount, o.createdAt, o.orderType, o.documentType,o.paymentMethod,
                      o.invoiceNumber
            ORDER BY o.createdAt DESC
            """)
    List<OrderListDTO> findAllOrdersForList();

    @Query("""
             SELECT
                 o.id AS id,
                 o.orderNumber AS orderNumber,
                 o.totalAmount AS totalAmount,
                 o.createdAt AS createdAt,
                 o.orderType AS orderType,
                 o.documentType AS documentType,
                 o.paymentMethod AS paymentMethod,
                 o.invoiceNumber AS invoiceNumber,
                 COUNT(i.id) AS itemCount,
                 COALESCE(SUM(i.purchasePrice * i.quantity), 0) AS totalCost
             FROM Order o
             LEFT JOIN o.items i
             WHERE o.createdAt >= :startDate
               AND o.createdAt < :endDate
               AND o.orderType='SALE'
             GROUP BY
                 o.id,
                 o.orderNumber,
                 o.totalAmount,
                 o.createdAt,
                 o.orderType,
                 o.documentType,
                 o.paymentMethod,
                 o.invoiceNumber
             ORDER BY o.createdAt DESC
            """)
    List<OrderListDTO> findOrdersForListBetween(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    @Query("""
                SELECT new com.ferreteria_edu.ferreteria_api.order.dto.OrderAnalyticsDTO(
                    o.id,
                    o.totalAmount,
                    o.createdAt,
                    COALESCE(i.quantity, 0),
                    COALESCE(i.purchasePrice, 0),
                    COALESCE(p.name, 'Artículo sin nombre'),
                    COALESCE(i.finalPrice, 0)
                )
                FROM Order o
                LEFT JOIN o.items i
                LEFT JOIN i.variant v
                LEFT JOIN v.product p
                WHERE o.orderType = OrderType.SALE
                ORDER BY o.createdAt DESC
            """)
    List<OrderAnalyticsDTO> findAllAnalyticsData();

    // ========================ANALYTICS - POR
    // PERÍODO=================================

    @Query("""
                SELECT new com.ferreteria_edu.ferreteria_api.order.dto.OrderAnalyticsDTO(
                    o.id,
                    o.totalAmount,
                    o.createdAt,
                    COALESCE(i.quantity, 0),
                    COALESCE(i.purchasePrice, 0),
                    COALESCE(p.name, 'Artículo sin nombre'),
                    COALESCE(i.finalPrice, 0)
                )
                FROM Order o
                LEFT JOIN o.items i
                LEFT JOIN i.variant v
                LEFT JOIN v.product p
                WHERE o.createdAt >= :startDate
                  AND o.createdAt < :endDate
                  AND o.orderType = OrderType.SALE
                ORDER BY o.createdAt DESC
            """)
    List<OrderAnalyticsDTO> findAnalyticsDataBetween(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
}
