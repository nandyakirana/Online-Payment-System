package com.dansmultipro.ops.service.impl;

import com.dansmultipro.ops.constant.Message;
import com.dansmultipro.ops.dto.CommonResponseDto;
import com.dansmultipro.ops.dto.CreateResponseDto;
import com.dansmultipro.ops.dto.PaginationResponseDto;
import com.dansmultipro.ops.dto.UpdateResponseDto;
import com.dansmultipro.ops.dto.payment_gateway.CreatePaymentGatewayRequestDto;
import com.dansmultipro.ops.dto.payment_gateway.PaymentGatewayResponseDto;
import com.dansmultipro.ops.dto.payment_gateway.UpdatePaymentGatewayRequestDto;
import com.dansmultipro.ops.exception.BadParameterException;
import com.dansmultipro.ops.exception.DataIntegrationException;
import com.dansmultipro.ops.exception.DuplicateDataException;
import com.dansmultipro.ops.exception.NotFoundException;
import com.dansmultipro.ops.model.PaymentGateway;
import com.dansmultipro.ops.repository.PaymentGatewayRepository;
import com.dansmultipro.ops.repository.PaymentGatewayUserRepository;
import com.dansmultipro.ops.service.PaymentGatewayService;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class PaymentGatewayServiceImpl extends BaseService implements PaymentGatewayService {
    private final PaymentGatewayRepository paymentGatewayRepository;
    private final PaymentGatewayUserRepository paymentGatewayUserRepository;

    public PaymentGatewayServiceImpl(PaymentGatewayRepository paymentGatewayRepository, PaymentGatewayUserRepository paymentGatewayUserRepository) {
        this.paymentGatewayRepository = paymentGatewayRepository;
        this.paymentGatewayUserRepository = paymentGatewayUserRepository;
    }

    @Transactional(rollbackOn = Exception.class)
    @Override
    public CreateResponseDto create(CreatePaymentGatewayRequestDto request) {
        if (paymentGatewayRepository.existsByCode(request.getCode())){
            throw new DuplicateDataException("Payment gateway code is already exist");
        }

        PaymentGateway gateway = new PaymentGateway();
        gateway.setCode(request.getCode());
        gateway.setName(request.getName());
        prepareCreate(gateway);

        paymentGatewayRepository.save(gateway);
        return new CreateResponseDto(gateway.getId(), Message.CREATE.getName());
    }

    @Override
    public PaginationResponseDto<PaymentGatewayResponseDto> getAll(Integer page, Integer size) {
        if (page < 1 || size < 1){
            throw new BadParameterException("Page or size must greater than 0");
        }

        Pageable pageable = PageRequest.of(page -1, size);
        Page<PaymentGateway> paymentGatewayPage = paymentGatewayRepository.findAll(pageable);

        List<PaymentGateway> paymentGateways = paymentGatewayPage.getContent();

        List<PaymentGatewayResponseDto> responseDtoList = new ArrayList<>();
        for (PaymentGateway item : paymentGateways){
            PaymentGatewayResponseDto dto = new PaymentGatewayResponseDto(item.getId(),
                    item.getCode(), item.getName(), item.getVersion());
            responseDtoList.add(dto);
        }

        PaginationResponseDto<PaymentGatewayResponseDto> paginationResponseDto =
                new PaginationResponseDto<>(responseDtoList, page, size, paymentGatewayPage.getTotalElements());
        return paginationResponseDto;
    }

    @Override
    public PaymentGatewayResponseDto getById(String id) {
        PaymentGateway gateway = paymentGatewayRepository.findById(UUID.fromString(id))
                .orElseThrow(() -> new NotFoundException("Payment gateway not found"));
        return new PaymentGatewayResponseDto(gateway.getId(), gateway.getName(),
                gateway.getName(), gateway.getVersion());
    }

    @Transactional(rollbackOn = Exception.class)
    @Override
    public UpdateResponseDto update(String id, UpdatePaymentGatewayRequestDto request) {
        PaymentGateway gateway = paymentGatewayRepository.findById(UUID.fromString(id))
                .orElseThrow(() -> new NotFoundException("Payment gateway not found"));

        if (!gateway.getVersion().equals(request.getVersion())) {
            throw new DataIntegrationException("Request version does not match current data version");
        }

        if (!gateway.getCode().equals(request.getCode())){
            if (paymentGatewayRepository.existsByCode(request.getCode())){
                throw new DuplicateDataException("Payment gateway code is already exists");
            }
        }

        gateway.setCode(request.getCode());
        gateway.setName(request.getName());
        gateway.setVersion(request.getVersion());
        paymentGatewayRepository.saveAndFlush(gateway);
        return new UpdateResponseDto(gateway.getVersion(), Message.UPDATE.getName());
    }

    @Transactional(rollbackOn = Exception.class)
    @Override
    public CommonResponseDto delete(String id) {
        PaymentGateway gateway = paymentGatewayRepository.findById(UUID.fromString(id))
                .orElseThrow(() -> new NotFoundException("Payment gateway not found"));

        if(paymentGatewayUserRepository.existsByGateway(gateway)){
            throw new DataIntegrationException("Payment gateway cant be deleted because having relation");
        }

        paymentGatewayRepository.delete(gateway);
        return new CommonResponseDto(Message.DELETE.getName());
    }
}
