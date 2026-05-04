package com.example.session5.dto.response;

import java.util.List;

public class PaginationResponse {
    private List<OrderSummary> data;
    private int totalPage;
    private long totalElement;
    private int currentPage;

    public PaginationResponse(List<OrderSummary> data, int totalPage, long totalElement, int currentPage) {
        this.data = data;
        this.totalPage = totalPage;
        this.totalElement = totalElement;
        this.currentPage = currentPage;
    }

    // Getters
    public List<OrderSummary> getData() { return data; }
    public int getTotalPage() { return totalPage; }
    public long getTotalElement() { return totalElement; }
    public int getCurrentPage() { return currentPage; }
}
