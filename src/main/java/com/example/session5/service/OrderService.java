package com.example.session5.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Pageable;

import com.example.session5.dto.response.OrderResponse;
import com.example.session5.dto.response.OrderSummary;
import com.example.session5.dto.response.PageResponse;
import com.example.session5.dto.response.PaginationResponse;

public interface OrderService {
    List<OrderResponse> getOrdersByStatus(String status);

    List<OrderResponse> getOrdersByCustomerName(String customerName);
    List<OrderResponse> getAllOrdersSorted(String field, String direction);
    PageResponse<OrderResponse> getOrdersPaged(int page, int size);
    List<OrderResponse> getHighValueOrdersOfCurrentMonth();
    PaginationResponse findAllAndPagination(Pageable pageable);

    PageResponse<OrderSummary> filterOrders(String status, BigDecimal minPrice, Pageable pageable);
}