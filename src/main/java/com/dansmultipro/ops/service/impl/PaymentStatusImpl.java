package com.dansmultipro.ops.service.impl;

import com.dansmultipro.ops.dto.PaginationResponseDto;
import com.dansmultipro.ops.dto.payment_status.PaymentStatusResponseDto;
import com.dansmultipro.ops.exception.BadParameterException;
import com.dansmultipro.ops.model.PaymentStatus;
import com.dansmultipro.ops.repository.PaymentStatusRepository;
import com.dansmultipro.ops.service.PaymentStatusService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PaymentStatusImpl extends BaseService implements PaymentStatusService {
    private final PaymentStatusRepository paymentStatusRepository;

    public PaymentStatusImpl(PaymentStatusRepository paymentStatusRepository) {
        this.paymentStatusRepository = paymentStatusRepository;
    }

    @Override
    public PaginationResponseDto<PaymentStatusResponseDto> getAll(Integer page, Integer size) {
        if (page < 1 || size < 1){
            throw new BadParameterException("Page or size must greater than 0");
        }

        Pageable pageable = PageRequest.of(page -1, size);
        Page<PaymentStatus> paymentStatusPage = paymentStatusRepository.findAll(pageable);

        List<PaymentStatus> paymentStatuses = paymentStatusPage.getContent();

        List<PaymentStatusResponseDto> responseDtoList = new ArrayList<>();
        for (PaymentStatus status : paymentStatuses){
            PaymentStatusResponseDto dto = new PaymentStatusResponseDto(status.getId(), status.getStatus());
            responseDtoList.add(dto);
        }

        PaginationResponseDto<PaymentStatusResponseDto> paginationResponseDto = new PaginationResponseDto<>(responseDtoList, page, size, paymentStatusPage.getTotalElements());
        return paginationResponseDto;
    }

    @Override
    public PaymentStatusResponseDto getById(String id) {
        var statusId = validateId(id);
        PaymentStatus status = paymentStatusRepository.findById(statusId)
                .orElseThrow(() -> new RuntimeException("Payment status not found"));
        return new PaymentStatusResponseDto(status.getId(), status.getStatus());
    }
}
