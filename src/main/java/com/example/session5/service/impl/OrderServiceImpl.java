package com.example.session5.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.core.PropertyReferenceException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.session5.dto.response.OrderResponse;
import com.example.session5.dto.response.OrderSummary;
import com.example.session5.dto.response.PageResponse;
import com.example.session5.dto.response.PaginationResponse;
import com.example.session5.entity.Order;
import com.example.session5.entity.enums.OrderStatus;
import com.example.session5.repository.OrderRepository;
import com.example.session5.service.OrderService;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;

    public OrderServiceImpl(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    // Hàm tiện ích nội bộ để map Entity -> DTO
    private OrderResponse mapToResponse(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getOrderCode(),
                order.getCustomerName(),
                order.getTotalPrice(),
                order.getStatus().name(),
                order.getCreatedAt());
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByStatus(String statusStr) {
        try {
            // Chuyển từ chuỗi sang Enum. Nếu truyền bậy (VD: "PENDIN"), Java sẽ ném
            // IllegalArgumentException
            OrderStatus status = OrderStatus.valueOf(statusStr.toUpperCase());

            return orderRepository.findByStatus(status)
                    .stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());

        } catch (IllegalArgumentException e) {
            // Trong dự án thực tế, ta ném ra Custom Exception để GlobalExceptionHandler bắt
            // và trả về mã 400 Bad Request
            throw new IllegalArgumentException("Trạng thái đơn hàng không hợp lệ: " + statusStr);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByCustomerName(String customerName) {
        return orderRepository.findByCustomerNameContainingIgnoreCase(customerName)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true) // Vẫn là truy vấn đọc, cần tối ưu readOnly
    public List<OrderResponse> getAllOrdersSorted(String field, String direction) {
        
        // 1. Chuẩn hóa hướng sắp xếp (Direction). Mặc định là Tăng dần (ASC)
        Sort.Direction sortDirection = Sort.Direction.ASC;
        if ("desc".equalsIgnoreCase(direction)) {
            sortDirection = Sort.Direction.DESC;
        }

        // 2. Tạo đối tượng Sort động
        Sort sort = Sort.by(sortDirection, field);

        try {
            // 3. Gọi hàm findAll(Sort) có sẵn của JpaRepository
            List<Order> orders = orderRepository.findAll(sort);

            // 4. Map Entity sang DTO
            return orders.stream()
                    .map(this::mapToResponse) // Tái sử dụng hàm map nội bộ
                    .collect(Collectors.toList());
                    
        } catch (PropertyReferenceException e) {
            // Xử lý bảo mật/UX: Nếu Frontend gửi sai tên field, ném ra lỗi Business
            // (GlobalExceptionHandler sẽ chụp lỗi này và trả về 400 Bad Request)
            throw new IllegalArgumentException("Không thể sắp xếp. Trường dữ liệu không tồn tại: " + field);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> getOrdersPaged(int page, int size) {
        // 1. Xử lý cạm bẫy Zero-based Index:
        // Đảm bảo page luôn >= 1 để tránh lỗi khi trừ 1.
        int validPage = (page > 0) ? page - 1 : 0; 
        int validSize = (size > 0) ? size : 5; // Mặc định size theo đề bài

        // 2. Khởi tạo cấu hình Sắp xếp (Sort) theo yêu cầu: "mới nhất trước"
        Sort sort = Sort.by("createdAt").descending();

        // 3. Khởi tạo đối tượng phân trang (Pageable)
        Pageable pageable = PageRequest.of(validPage, validSize, sort);

        // 4. Query Database (Hibernate sẽ tự động sinh lệnh LIMIT và OFFSET)
        Page<Order> orderPage = orderRepository.findAll(pageable);

        // 5. Dùng hàm .map() của Page để chuyển List Entity sang List DTO
        Page<OrderResponse> responsePage = orderPage.map(this::mapToResponse);

        // 6. Đóng gói vào PageResponse chuẩn mực
        return new PageResponse<>(
                page, // Trả lại page gốc (1-based) cho Client
                responsePage.getTotalPages(),
                responsePage.getTotalElements(),
                responsePage.getSize(),
                responsePage.getContent() // Lấy List<OrderResponse> ra
        );
    }

    @Override
    @Transactional(readOnly = true) // Tối ưu Hibernate cache và MySQL Read Lock
    public List<OrderResponse> getHighValueOrdersOfCurrentMonth() {
        // 1. Tính toán ngày đầu tiên của tháng hiện tại (00:00:00)
        YearMonth currentMonth = YearMonth.now();
        LocalDateTime startDate = currentMonth.atDay(1).atStartOfDay();

        // 2. Tính toán ngày cuối cùng của tháng hiện tại (23:59:59.999999999)
        LocalDateTime endDate = currentMonth.atEndOfMonth().atTime(23, 59, 59, 999999999);

        // 3. Gọi DB bằng tham số đã tính toán
        List<Order> orders = orderRepository.findHighValueOrdersInPeriod(startDate, endDate);

        // 4. Map sang DTO
        return orders.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true) // Tối ưu MySQL Read Lock
    public PaginationResponse findAllAndPagination(Pageable pageable) {
        // 1. Gọi Repository để lấy ra Page<OrderSummary> (Dữ liệu đã được gọt dũa ở tầng DB)
        Page<OrderSummary> orderPage = orderRepository.findAllAndPagination(pageable);

        // 2. Đóng gói vào PaginationResponse theo yêu cầu
        return new PaginationResponse(
                orderPage.getContent(),             // List<OrderSummary>
                orderPage.getTotalPages(),          // int totalPage
                orderPage.getTotalElements(),       // long totalElement
                pageable.getPageNumber() + 1        // Trả về số trang thân thiện với UI (1-based)
        );
    }

    @Override
    @Transactional(readOnly = true) // Luôn dùng cho Read/Select
    public PageResponse<OrderSummary> filterOrders(String statusStr, BigDecimal minPrice, Pageable pageable) {
        
        // 1. Xử lý an toàn Enum Status
        OrderStatus statusEnum = null;
        if (statusStr != null && !statusStr.trim().isEmpty()) {
            try {
                statusEnum = OrderStatus.valueOf(statusStr.toUpperCase());
            } catch (IllegalArgumentException e) {
                // Ném lỗi Business để ControllerAdvice bắt (mã 400 Bad Request)
                throw new IllegalArgumentException("Trạng thái đơn hàng không hợp lệ: " + statusStr);
            }
        }

        // 2. Gọi DB (Dữ liệu đã được Projection trực tiếp thành OrderSummary)
        Page<OrderSummary> pageResult = orderRepository.filterOrders(statusEnum, minPrice, pageable);

        // 3. Đóng gói vào PageResponse chuẩn mực
        return new PageResponse<>(
                pageable.getPageNumber() + 1, // Trả về page 1-based cho UI
                pageResult.getTotalPages(),
                pageResult.getTotalElements(),
                pageResult.getSize(),
                pageResult.getContent()
        );
    }
}
