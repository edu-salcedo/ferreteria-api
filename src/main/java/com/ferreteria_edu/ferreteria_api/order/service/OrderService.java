package com.ferreteria_edu.ferreteria_api.order.service;

import com.ferreteria_edu.ferreteria_api.enun.DocumentType;
import com.ferreteria_edu.ferreteria_api.enun.OrderType;
import com.ferreteria_edu.ferreteria_api.enun.PaymentMethod;
import com.ferreteria_edu.ferreteria_api.enun.OrderStatus;
import com.ferreteria_edu.ferreteria_api.exception.InsufficientStockException;
import com.ferreteria_edu.ferreteria_api.exception.ResourceNotFoundException;
import com.ferreteria_edu.ferreteria_api.order.mapper.OrderItemMapper;
import com.ferreteria_edu.ferreteria_api.order.mapper.OrderMapper;
import com.ferreteria_edu.ferreteria_api.order.dto.OrderAnalyticsDTO;
import com.ferreteria_edu.ferreteria_api.order.dto.OrderItemRequestDTO;
import com.ferreteria_edu.ferreteria_api.order.dto.OrderItemResponseDTO;
import com.ferreteria_edu.ferreteria_api.order.dto.OrderListDTO;
import com.ferreteria_edu.ferreteria_api.order.dto.OrderRequestDTO;
import com.ferreteria_edu.ferreteria_api.order.dto.OrderResponseDTO;
import com.ferreteria_edu.ferreteria_api.order.entity.Invoice;
import com.ferreteria_edu.ferreteria_api.order.entity.Order;
import com.ferreteria_edu.ferreteria_api.order.entity.OrderItem;
import com.ferreteria_edu.ferreteria_api.order.repository.InvoiceRepository;
import com.ferreteria_edu.ferreteria_api.order.repository.OrderRepository;
import com.ferreteria_edu.ferreteria_api.product.entity.ProductVariant;
import com.ferreteria_edu.ferreteria_api.product.repository.ProductVariantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.time.DayOfWeek;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class OrderService {

        private final OrderRepository orderRepository;
        private final ProductVariantRepository variantRepository;
        private final InvoiceRepository invoiceRepository;

        // ----------------- 1. CREAR COMPROBANTE DESDE CERO -----------------
        @Transactional
        public OrderResponseDTO createOrder(OrderRequestDTO dto) {
                return buildOrder(dto, true);
        }

        // ----------------- 2. CALCULAR EN PANTALLA (SIN GUARDAR EN BD)

        public OrderResponseDTO calculateOrder(OrderRequestDTO request) {
                return buildOrder(request, false);
        }

        // ----------------- 3. CONVERTIR UN PRESUPUESTO EXISTENTE A VENTA REA
        // ----------------- 4. MÉTODOS DE LECTURA (CRUD) -----------------
        public OrderResponseDTO getOrderById(Long id) {
                Order order = orderRepository.findById(id)
                                .orElseThrow(() -> new ResourceNotFoundException("No se encontró orden con ID: " + id));
                return OrderMapper.toResponse(order);
        }

        public List<OrderResponseDTO> getAllOrders() {
                // 🌟 Use the fast EntityGraph method but map it back to your original Response
                // DTO
                return orderRepository.findAllWithItems().stream()
                                .map(OrderMapper::toResponse)
                                .toList();
        }

        // ----------------- 6. CONSULTA OPTIMIZADA PARA DASHBOARDS -----------------
        public List<OrderAnalyticsDTO> getAnalyticsData(String filter) {

                LocalDate today = LocalDate.now();
                LocalDateTime startDate = null;
                LocalDateTime endDate = null;

                switch (filter == null ? "all" : filter.toLowerCase()) {

                        case "today":
                                startDate = today.atStartOfDay();
                                endDate = today.plusDays(1).atStartOfDay();
                                break;

                        case "week":
                                LocalDate monday = today.with(DayOfWeek.MONDAY);

                                startDate = monday.atStartOfDay();
                                endDate = monday.plusDays(7).atStartOfDay();
                                break;

                        case "month":
                                LocalDate firstDayOfMonth = today.withDayOfMonth(1);

                                startDate = firstDayOfMonth.atStartOfDay();
                                endDate = firstDayOfMonth.plusMonths(1).atStartOfDay();
                                break;

                        case "year":
                                LocalDate firstDayOfYear = today.withDayOfYear(1);

                                startDate = firstDayOfYear.atStartOfDay();
                                endDate = firstDayOfYear.plusYears(1).atStartOfDay();
                                break;

                        case "all":
                        default:
                                break;
                }

                List<OrderAnalyticsDTO> data;

                if (startDate != null && endDate != null) {

                        data = orderRepository.findAnalyticsDataBetween(startDate, endDate);

                } else {

                        data = orderRepository.findAllAnalyticsData();
                }
                return data;
        }

        public List<OrderListDTO> getOrdersForList(String filter) {

                LocalDate today = LocalDate.now();
                LocalDateTime startDate;
                LocalDateTime endDate;

                String selectedFilter = filter == null ? "all" : filter.toLowerCase();

                switch (selectedFilter) {

                        case "today":
                                startDate = today.atStartOfDay();
                                endDate = today.plusDays(1).atStartOfDay();
                                break;

                        case "week":
                                LocalDate monday = today.with(DayOfWeek.MONDAY);
                                startDate = monday.atStartOfDay();
                                endDate = monday.plusDays(7).atStartOfDay();
                                break;

                        case "month":
                                LocalDate firstDayOfMonth = today.withDayOfMonth(1);
                                startDate = firstDayOfMonth.atStartOfDay();
                                endDate = firstDayOfMonth.plusMonths(1).atStartOfDay();
                                break;

                        case "year":
                                LocalDate firstDayOfYear = today.withDayOfYear(1);
                                startDate = firstDayOfYear.atStartOfDay();
                                endDate = firstDayOfYear.plusYears(1).atStartOfDay();
                                break;

                        case "all":
                        default:

                                return orderRepository.findAllOrdersForList();
                }

                return orderRepository.findOrdersForListBetween(startDate, endDate);
        }

        public List<OrderResponseDTO> getOrdersByType(String orderType) {
                com.ferreteria_edu.ferreteria_api.enun.OrderType type = com.ferreteria_edu.ferreteria_api.enun.OrderType
                                .valueOf(orderType);

                // 🌟 Aseguramos que retorne la lista clásica mapeada correctamente
                return orderRepository.findByOrderType(type).stream()
                                .map(OrderMapper::toResponse)
                                .toList();
        }

        @Transactional
        public OrderResponseDTO updateOrder(Long orderId, OrderRequestDTO dto) {
                Order order = orderRepository.findById(orderId)
                                .orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada"));

                // DEVOLVER STOCK ANTERIOR (Solo si no era un presupuesto original)
                if (!order.isBudget()) {
                        for (OrderItem old : order.getItems()) {
                                ProductVariant variant = old.getVariant();
                                variant.setStock(variant.getStock() + old.getQuantity());
                                variantRepository.save(variant);
                        }
                }

                order.getItems().clear();
                BigDecimal total = BigDecimal.ZERO;

                for (OrderItemRequestDTO itemDTO : dto.getItems()) {
                        ProductVariant variant = variantRepository.findById(itemDTO.getVariantId())
                                        .orElseThrow(() -> new ResourceNotFoundException("Variante no encontrada"));

                        // VALIDAR Y RESTAR STOCK NUEVO (Solo si el nuevo estado NO es presupuesto)
                        boolean esNuevoPresupuesto = OrderType.BUDGET.equals(dto.getOrderType());
                        if (!esNuevoPresupuesto) {
                                if (variant.getStock() < itemDTO.getQuantity()) {
                                        throw new InsufficientStockException(
                                                        "Stock insuficiente: " + variant.getMeasure());
                                }
                                variant.setStock(variant.getStock() - itemDTO.getQuantity());
                                variantRepository.save(variant);
                        }

                        BigDecimal unitPrice = variant.getSalePrice() != null ? variant.getSalePrice()
                                        : BigDecimal.ZERO;
                        BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(itemDTO.getQuantity()));

                        OrderItem item = new OrderItem();
                        item.setOrder(order);
                        item.setVariant(variant);
                        item.setProductName(variant.getProduct().getName());
                        item.setMeasure(variant.getMeasure());
                        item.setQuantity(itemDTO.getQuantity());
                        item.setUnitPrice(unitPrice);
                        item.setSubtotal(subtotal);
                        item.setPurchasePrice(variant.getPurchasePrice() != null ? variant.getPurchasePrice()
                                        : BigDecimal.ZERO);
                        item.setFinalPrice(unitPrice);
                        item.setDiscountApplied(BigDecimal.ZERO);
                        order.addItem(item);
                        total = total.add(subtotal);
                }

                order.setSubtotal(total);
                order.setTotalAmount(total);
                order.setPaymentMethod(dto.getPaymentMethod());
                if (dto.getOrderType() != null) {
                        order.setOrderType(dto.getOrderType());
                }

                if (dto.getDocumentType() != null) {
                        order.setDocumentType(dto.getDocumentType());
                }

                return OrderMapper.toResponse(orderRepository.save(order));
        }

        // ----------------- 6. ELIMINAR COMPROBANTE -----------------
        @Transactional
        public void deleteOrder(Long id) {
                Order order = orderRepository.findById(id)
                                .orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada"));

                // DEVOLVER STOCK AL ELIMINAR (Solo si no era presupuesto)
                if (!order.isBudget()) {
                        for (OrderItem item : order.getItems()) {
                                ProductVariant variant = item.getVariant();
                                variant.setStock(variant.getStock() + item.getQuantity());
                                variantRepository.save(variant);
                        }
                }

                orderRepository.delete(order);
        }

        // ----------------- 7. MÉTODO PRIVADO PARA ARMAR COMPROBANTES CON LOGICA ARCA

        private OrderResponseDTO buildOrder(OrderRequestDTO request, boolean persist) {

                PaymentMethod paymentMethod = request.getPaymentMethod() != null ? request.getPaymentMethod()
                                : PaymentMethod.EFECTIVO;
                BigDecimal discountPercent = request.getDiscount() != null ? request.getDiscount() : BigDecimal.ZERO;
                BigDecimal surchargePercent = paymentMethod == PaymentMethod.TARJETA ? BigDecimal.valueOf(10)
                                : BigDecimal.ZERO;

                List<OrderItemResponseDTO> items = new ArrayList<>();
                BigDecimal orderSubTotal = BigDecimal.ZERO;
                BigDecimal orderTotal = BigDecimal.ZERO;

                Order order = null;

                if (persist) {
                        order = new Order();
                        order.setPaymentMethod(paymentMethod);
                        order.setCreatedAt(LocalDateTime.now());
                        order.setInvoice(request.isInvoice());
                        order.setDiscount(discountPercent);
                        order.setSurcharge(surchargePercent);
                        order.setOrderType(request.getOrderType());
                        order.setDocumentType(request.getDocumentType());
                        order.setOrderState(OrderStatus.PENDING_BUDGET);

                        if (OrderType.SALE.equals(request.getOrderType())) {
                                Long nextOrderNumber = orderRepository.findLastGlobalOrderNumber() + 1;
                                order.setOrderNumber(nextOrderNumber);
                                order.setOrderState(OrderStatus.FINALIZED_SALE);
                        } else {
                                order.setOrderNumber(null);
                        }

                }

                // Bucle para calcular los productos
                for (OrderItemRequestDTO itemReq : request.getItems()) {

                        ProductVariant variant = variantRepository.findById(itemReq.getVariantId())
                                        .orElseThrow(() -> new ResourceNotFoundException(
                                                        "Variante no encontrada con ID: " + itemReq.getVariantId()));

                        boolean esPresupuesto = OrderType.BUDGET.equals(request.getOrderType());

                        if (persist && !esPresupuesto && variant.getStock() < itemReq.getQuantity()) {
                                throw new InsufficientStockException("Stock insuficiente para: "
                                                + variant.getProduct().getName() + "-" + variant.getMeasure());
                        }

                        BigDecimal unitPrice = variant.getSalePrice() != null ? variant.getSalePrice()
                                        : BigDecimal.ZERO;

                        // Matemáticas de Descuentos y Recargos
                        BigDecimal discountAmount = unitPrice.multiply(discountPercent)
                                        .divide(BigDecimal.valueOf(100), 2, java.math.RoundingMode.HALF_UP);
                        BigDecimal priceWithDiscount = unitPrice.subtract(discountAmount);

                        BigDecimal finalPrice = priceWithDiscount;
                        if (paymentMethod == PaymentMethod.TARJETA) {
                                BigDecimal surchargeAmount = priceWithDiscount.multiply(surchargePercent)
                                                .divide(BigDecimal.valueOf(100), 2, java.math.RoundingMode.HALF_UP);
                                finalPrice = priceWithDiscount.add(surchargeAmount);
                        }

                        if (finalPrice == null)
                                finalPrice = unitPrice;

                        BigDecimal subTotal = finalPrice.multiply(BigDecimal.valueOf(itemReq.getQuantity()));

                        BigDecimal discountApplied = unitPrice.subtract(finalPrice);
                        if (discountApplied == null || discountApplied.compareTo(BigDecimal.ZERO) < 0) {
                                discountApplied = BigDecimal.ZERO;
                        }

                        // Llenamos el DTO de los items individuales
                        OrderItemResponseDTO itemDTO = new OrderItemResponseDTO();
                        itemDTO.setVariantId(variant.getId());
                        itemDTO.setProductName(variant.getProduct().getName());
                        itemDTO.setPurchasePrice(variant.getPurchasePrice());
                        itemDTO.setMeasure(variant.getMeasure());
                        itemDTO.setQuantity(itemReq.getQuantity());
                        itemDTO.setFinalPrice(finalPrice);
                        itemDTO.setDiscountApplied(discountPercent);
                        itemDTO.setUnitPrice(unitPrice);
                        itemDTO.setSubtotal(subTotal);
                        itemDTO.setImg(variant.getProduct().getImg());
                        items.add(itemDTO);

                        // Aquí sumamos los valores reales
                        orderSubTotal = orderSubTotal
                                        .add(unitPrice.multiply(BigDecimal.valueOf(itemReq.getQuantity())));
                        orderTotal = orderTotal.add(subTotal);

                        if (persist) {
                                if (!esPresupuesto) {
                                        variant.setStock(variant.getStock() - itemReq.getQuantity());
                                        variantRepository.save(variant);
                                }

                                OrderItem item = OrderItemMapper.toEntity(itemReq, variant, order, finalPrice,
                                                discountApplied, subTotal);
                                order.addItem(item);
                        }
                }

                // !!! NUEVO BLOQUE DE GUARDADO: Ahora que terminó el bucle, tenemos los totales
                // reales
                if (persist) {
                        order.setSubtotal(orderSubTotal); // Seteamos subtotal real
                        order.setTotalAmount(orderTotal); // Seteamos total real
                        order = orderRepository.save(order);// Guardamos la orden primero para generar su ID
                        // Válido para cualquier método de pago en
                        if (persist && OrderType.SALE.equals(request.getOrderType())) {

                                DocumentType docType = request.getDocumentType() != null ? request.getDocumentType()
                                                : DocumentType.TICKET;
                                if (!DocumentType.DELIVERY_NOTE.equals(docType)) {
                                        long lastInvoiceNumber = invoiceRepository.findLastInvoiceNumber(docType.name())
                                                        + 1;

                                        Invoice fiscalInvoice = new Invoice();
                                        fiscalInvoice.setOrder(order);
                                        fiscalInvoice.setPosNumber(1);
                                        fiscalInvoice.setInvoiceNumber(lastInvoiceNumber);
                                        fiscalInvoice.setInvoiceType(docType.name());
                                        fiscalInvoice.setInvoiceAmount(orderTotal);
                                        // 3. Persistimos la relación bidireccional en la Base de Datos
                                        fiscalInvoice = invoiceRepository.save(fiscalInvoice);
                                        order.setInvoiceNumber(lastInvoiceNumber);
                                        order.setFiscalInvoice(fiscalInvoice);
                                }
                                orderRepository.save(order);
                        }
                }

                // Preparamos respuesta para el Frontend
                OrderResponseDTO response = new OrderResponseDTO();
                response.setItems(items);
                response.setPaymentMethod(paymentMethod);
                response.setCreatedAt(LocalDateTime.now());
                response.setSubTotal(orderSubTotal);
                response.setTotalAmount(orderTotal);
                response.setTotalSurcharge(surchargePercent);
                return response;
        }

        public Long getLastOrderId() {
                // Buscamos la última entidad completa guardada de forma óptima
                return orderRepository.findFirstByOrderByIdDesc()
                                .map(Order::getId) // Si existe, extraemos su ID
                                .orElse(0L); // Si no existe (DB vacía), devolvemos 0
        }
}
