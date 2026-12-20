package com.ferreteria_edu.ferreteria_api.order.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.ferreteria_edu.ferreteria_api.order.entity.Invoice;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    @Query("SELECT COALESCE(MAX(i.invoiceNumber), 0) FROM Invoice i WHERE i.invoiceType = :invoiceType")

    Long findLastInvoiceNumber(@Param("invoiceType") String invoiceType);

    // Busca una factura asociada a una orden específica de la ferretería
    Optional<Invoice> findByOrderId(Long orderId);

    // Busca si ya existe una combinación exacta de punto de venta, número y tipo
    // (para controles internos)
    Optional<Invoice> findByPosNumberAndInvoiceNumberAndInvoiceType(Integer posNumber, Long invoiceNumber,
            String invoiceType);

}
