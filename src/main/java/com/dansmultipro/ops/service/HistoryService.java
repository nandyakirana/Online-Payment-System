package com.dansmultipro.ops.service;

import com.dansmultipro.ops.dto.PaginationResponseDto;
import com.dansmultipro.ops.dto.history.HistoryResponseDto;

import java.util.List;

public interface HistoryService {
    PaginationResponseDto<HistoryResponseDto> getAll(Integer page, Integer size);
}
