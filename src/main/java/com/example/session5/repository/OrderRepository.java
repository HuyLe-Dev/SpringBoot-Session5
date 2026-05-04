package com.example.session5.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.session5.dto.response.OrderSummary;
import com.example.session5.entity.Order;
import com.example.session5.entity.enums.OrderStatus;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    // Tìm theo Enum Status
    List<Order> findByStatus(OrderStatus status);

    // Tìm theo tên chứa chuỗi, không phân biệt hoa thường
    List<Order> findByCustomerNameContainingIgnoreCase(String name);

    @Query("SELECT o FROM Order o " +
           "WHERE o.createdAt >= :startDate AND o.createdAt <= :endDate " +
           "AND o.totalPrice > (" +
           "   SELECT AVG(o2.totalPrice) FROM Order o2 " +
           "   WHERE o2.createdAt >= :startDate AND o2.createdAt <= :endDate" +
           ")")
    List<Order> findHighValueOrdersInPeriod(
            @Param("startDate") LocalDateTime startDate, 
            @Param("endDate") LocalDateTime endDate);

    @Query("SELECT new com.enterprise.ecommerce.dto.response.OrderSummary(o.orderCode, o.customerName, o.totalPrice) " +
           "FROM Order o")
    Page<OrderSummary> findAllAndPagination(Pageable pageable);

    @Query("SELECT new com.enterprise.ecommerce.dto.response.OrderSummary(o.orderCode, o.customerName, o.totalPrice) " +
           "FROM Order o " +
           "WHERE (:status IS NULL OR o.status = :status) " +
           "AND (:minPrice IS NULL OR o.totalPrice >= :minPrice)")
    Page<OrderSummary> filterOrders(
            @Param("status") OrderStatus status,
            @Param("minPrice") BigDecimal minPrice,
            Pageable pageable);
}
