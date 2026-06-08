package com.dansmultipro.ops.dto;

import java.util.List;

public class PaginationResponseDto<T> {
    private List<T> data;
    private Integer page;
    private Integer size;
    private Long total;

    public PaginationResponseDto() {
    }

    public PaginationResponseDto(List<T> data, Integer page, Integer size, Long total) {
        this.data = data;
        this.page = page;
        this.size = size;
        this.total = total;
    }

    public List<T> getData() {
        return data;
    }

    public Integer getPage() {
        return page;
    }

    public Integer getSize() {
        return size;
    }

    public Long getTotal() {
        return total;
    }
}
