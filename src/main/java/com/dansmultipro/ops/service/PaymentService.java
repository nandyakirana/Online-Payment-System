package com.dansmultipro.ops.service;

import com.dansmultipro.ops.dto.CommonResponseDto;
import com.dansmultipro.ops.dto.CreateResponseDto;
import com.dansmultipro.ops.dto.PaginationResponseDto;
import com.dansmultipro.ops.dto.payment.CreatePaymentRequestDto;
import com.dansmultipro.ops.dto.payment.PaymentResponseDto;

public interface PaymentService {
    CreateResponseDto create(CreatePaymentRequestDto request);

    PaginationResponseDto<PaymentResponseDto> getAll(Integer page, Integer size);

    PaymentResponseDto getById(String id);

    CommonResponseDto update(String paymentId, String status);
}
