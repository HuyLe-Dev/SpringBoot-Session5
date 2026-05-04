package com.example.session5.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.session5.dto.response.OrderResponse;
import com.example.session5.dto.response.OrderSummary;
import com.example.session5.dto.response.PageResponse;
import com.example.session5.dto.response.PaginationResponse;
import com.example.session5.service.OrderService;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Endpoint: GET /api/v1/orders/searchStatus?status=PENDING
    @GetMapping("/searchStatus")
    public ResponseEntity<List<OrderResponse>> searchByStatus(@RequestParam("status") String status) {
        List<OrderResponse> responses = orderService.getOrdersByStatus(status);
        return ResponseEntity.ok(responses);
    }

    // Endpoint: GET /api/v1/orders/searchByCustomer?customerName=John
    @GetMapping("/searchByCustomer")
    public ResponseEntity<List<OrderResponse>> searchByCustomer(@RequestParam("customerName") String customerName) {
        List<OrderResponse> responses = orderService.getOrdersByCustomerName(customerName);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/sort")
    public ResponseEntity<List<OrderResponse>> getOrdersSorted(
            @RequestParam(value = "sortBy", defaultValue = "id") String sortBy,
            @RequestParam(value = "dir", defaultValue = "asc") String dir) {

        List<OrderResponse> responses = orderService.getAllOrdersSorted(sortBy, dir);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/paging")
    public ResponseEntity<PageResponse<OrderResponse>> getOrdersPaged(
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "5") int size) {

        PageResponse<OrderResponse> response = orderService.getOrdersPaged(page, size);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/high-value")
    public ResponseEntity<List<OrderResponse>> getHighValueOrders() {
        List<OrderResponse> response = orderService.getHighValueOrdersOfCurrentMonth();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/findAllAndSearch")
    public ResponseEntity<PaginationResponse> getOrderSummaries(
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "5") int size) {

        // Xử lý trừ đi 1 để tương thích với cấu trúc 0-based index của Spring Data
        int validPage = (page > 0) ? page - 1 : 0;
        int validSize = (size > 0) ? size : 5;

        // Khởi tạo Pageable
        Pageable pageable = PageRequest.of(validPage, validSize);

        // Gọi Service
        PaginationResponse response = orderService.findAllAndPagination(pageable);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/filter")
    public ResponseEntity<PageResponse<OrderSummary>> filterOrders(
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "minPrice", required = false) BigDecimal minPrice,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "sortBy", defaultValue = "createdAt") String sortBy,
            @RequestParam(value = "dir", defaultValue = "desc") String dir) {

        // 1. Xử lý logic 0-based page cho Spring Data
        int validPage = (page > 0) ? page - 1 : 0;
        int validSize = (size > 0) ? size : 10;

        // 2. Xử lý Sort
        Sort.Direction sortDirection = "asc".equalsIgnoreCase(dir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Sort sort = Sort.by(sortDirection, sortBy);

        // 3. Đóng gói Pageable
        Pageable pageable = PageRequest.of(validPage, validSize, sort);

        // 4. Gọi Service
        PageResponse<OrderSummary> response = orderService.filterOrders(status, minPrice, pageable);

        return ResponseEntity.ok(response);
    }
}
