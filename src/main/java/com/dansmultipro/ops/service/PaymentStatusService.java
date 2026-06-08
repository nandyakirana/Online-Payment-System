package com.dansmultipro.ops.service;

import com.dansmultipro.ops.dto.PaginationResponseDto;
import com.dansmultipro.ops.dto.payment_status.PaymentStatusResponseDto;

public interface PaymentStatusService {
    PaginationResponseDto<PaymentStatusResponseDto> getAll(Integer page, Integer size);

    PaymentStatusResponseDto getById(String id);
}
