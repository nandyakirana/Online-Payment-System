package com.dansmultipro.ops.service;

import com.dansmultipro.ops.dto.CommonResponseDto;
import com.dansmultipro.ops.dto.CreateResponseDto;
import com.dansmultipro.ops.dto.PaginationResponseDto;
import com.dansmultipro.ops.dto.UpdateResponseDto;
import com.dansmultipro.ops.dto.payment_gateway.CreatePaymentGatewayRequestDto;
import com.dansmultipro.ops.dto.payment_gateway.PaymentGatewayResponseDto;
import com.dansmultipro.ops.dto.payment_gateway.UpdatePaymentGatewayRequestDto;

public interface PaymentGatewayService {
    CreateResponseDto create (CreatePaymentGatewayRequestDto request);

    PaginationResponseDto<PaymentGatewayResponseDto> getAll(Integer page, Integer size);

    PaymentGatewayResponseDto getById(String id);

    UpdateResponseDto update (String id, UpdatePaymentGatewayRequestDto request);

    CommonResponseDto delete (String id);
}
