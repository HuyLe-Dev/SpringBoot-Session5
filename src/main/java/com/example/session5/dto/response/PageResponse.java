package com.example.session5.dto.response;

import java.util.List;

public class PageResponse<T> {
    private int currentPage;
    private int totalPages;
    private long totalElements;
    private int pageSize;
    private List<T> data; // Mảng chứa dữ liệu thực tế

    public PageResponse(int currentPage, int totalPages, long totalElements, int pageSize, List<T> data) {
        this.currentPage = currentPage;
        this.totalPages = totalPages;
        this.totalElements = totalElements;
        this.pageSize = pageSize;
        this.data = data;
    }

    // Getters
    public int getCurrentPage() { return currentPage; }
    public int getTotalPages() { return totalPages; }
    public long getTotalElements() { return totalElements; }
    public int getPageSize() { return pageSize; }
    public List<T> getData() { return data; }
}