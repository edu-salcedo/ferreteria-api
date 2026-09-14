package com.ferreteria_edu.ferreteria_api.order.controller;

import com.ferreteria_edu.ferreteria_api.enun.DocumentType;
import com.ferreteria_edu.ferreteria_api.order.dto.OrderRequestDTO;
import com.ferreteria_edu.ferreteria_api.order.dto.OrderResponseDTO;
import com.ferreteria_edu.ferreteria_api.order.dto.OrderAnalyticsDTO;
import com.ferreteria_edu.ferreteria_api.order.dto.OrderListDTO;
import com.ferreteria_edu.ferreteria_api.order.service.OrderService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@AllArgsConstructor
@RequestMapping("order")
public class OrderController {
    private final OrderService service;

    @PostMapping()
    public ResponseEntity<OrderResponseDTO> create(@RequestBody OrderRequestDTO request) {
        return ResponseEntity.ok(service.createOrder(request));
    }

    @PostMapping("/preview")
    public ResponseEntity<OrderResponseDTO> previewOrder(@RequestBody OrderRequestDTO request) {
        return ResponseEntity.ok(service.calculateOrder(request));
    }

    @PutMapping("/{id}/convert-to-sale")
    public ResponseEntity<OrderResponseDTO> convertBudgetToSale(
            @PathVariable Long id,
            @RequestParam DocumentType targetDocumentType,
            @RequestParam(required = false) Integer posNumber,
            @RequestParam(required = false) Long invoiceNumber,
            @RequestParam(required = false) String invoiceType) {
        return ResponseEntity
                .ok(service.convertBudgetToSale(id, targetDocumentType, posNumber, invoiceNumber, invoiceType));
    }

    @GetMapping
    public ResponseEntity<List<OrderResponseDTO>> getAllOrders(@RequestParam(required = false) String orderType) {
        if (orderType != null && !orderType.isEmpty()) {
            return ResponseEntity.ok(service.getOrdersByType(orderType.toUpperCase()));
        }
        return ResponseEntity.ok(service.getAllOrders());
    }

    @GetMapping("/analytics")
public ResponseEntity<List<OrderAnalyticsDTO>> getAnalyticsData(
        @RequestParam(defaultValue = "all") String filter) {

    return ResponseEntity.ok(service.getAnalyticsData(filter));
}

@GetMapping("/list")
public ResponseEntity<List<OrderListDTO>> getOrdersForList(
        @RequestParam(defaultValue = "all") String filter) {

    return ResponseEntity.ok(
            service.getOrdersForList(filter)
    );
}

@GetMapping("/{id}")
public ResponseEntity<OrderResponseDTO> getOrderById( @PathVariable Long id) {

    return ResponseEntity.ok( service.getOrderById(id));
}

    @PutMapping("/{id}")
    public ResponseEntity<OrderResponseDTO> updateOrder(@PathVariable Long id, @RequestBody OrderRequestDTO request) {
        return ResponseEntity.ok(service.updateOrder(id, request));
    }

    @DeleteMapping("/{id}")

    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        service.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/last-id")
    public ResponseEntity<Map<String, Long>> getLastOrderId() {
        return ResponseEntity.ok(java.util.Collections.singletonMap("lastId", service.getLastOrderId()));
    }
}
