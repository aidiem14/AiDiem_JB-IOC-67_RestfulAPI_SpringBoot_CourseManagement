package com.example.coursemanagement.model.dto.response;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class PageData<T> {
    private List<T> items;
    private PaginationMeta pagination;

    @Data
    @Builder
    public static class PaginationMeta {
        private int currentPage;
        private int pageSize;
        private int totalPages;
        private long totalItems;
    }
}
