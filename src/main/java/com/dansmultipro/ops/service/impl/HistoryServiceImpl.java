package com.dansmultipro.ops.service.impl;

import com.dansmultipro.ops.constant.RoleCode;
import com.dansmultipro.ops.dto.PaginationResponseDto;
import com.dansmultipro.ops.dto.history.HistoryResponseDto;
import com.dansmultipro.ops.exception.BadParameterException;
import com.dansmultipro.ops.exception.NotFoundException;
import com.dansmultipro.ops.model.History;
import com.dansmultipro.ops.model.User;
import com.dansmultipro.ops.repository.HistoryRepository;
import com.dansmultipro.ops.repository.PaymentGatewayUserRepository;
import com.dansmultipro.ops.repository.UserRepository;
import com.dansmultipro.ops.service.HistoryService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class HistoryServiceImpl extends BaseService implements HistoryService {
    private final HistoryRepository historyRepository;
    private final UserRepository userRepository;
    private final PaymentGatewayUserRepository paymentGatewayUserRepository;

    public HistoryServiceImpl(HistoryRepository historyRepository, UserRepository userRepository, PaymentGatewayUserRepository paymentGatewayUserRepository) {
        this.historyRepository = historyRepository;
        this.userRepository = userRepository;
        this.paymentGatewayUserRepository = paymentGatewayUserRepository;
    }

    @Override
    @Cacheable(value = "histories", key = "'page:'+#page+'size:'+#size")
    public PaginationResponseDto<HistoryResponseDto> getAll(Integer page, Integer size) {
        if (page < 1 || size < 1){
            throw new BadParameterException("Page or size must greater than 0");
        }

        Pageable pageable = PageRequest.of(page -1, size);

        var principalId = principalService.getPrincipal().getId();
        User user = userRepository.findById(principalId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        String role = user.getRole().getCode();
        Page<History> histories = null;

        if (RoleCode.CUSTOMER.name().equals(role)) {
            histories = historyRepository.findByPayment_Customer(user, pageable);
        }

        if (RoleCode.GATEWAY.name().equals(role)) {
            histories = historyRepository.findByPaymentGatewayUser(user.getId(), pageable);
        }

        if (RoleCode.SA.name().equals(role)) {
            histories = historyRepository.findAll(pageable);

        }

        List<HistoryResponseDto> response = new ArrayList<>();
        for (History history : histories.getContent()) {
            response.add(new HistoryResponseDto(history.getId(),
                    history.getPayment().getCustomer().getName(),
                    history.getPayment().getProduct().getName(),
                    history.getPayment().getAmount(), history.getStatus().getStatus()));

        }

        PaginationResponseDto<HistoryResponseDto> paginationResponseDto =
                new PaginationResponseDto<>(response, page, size, histories.getTotalElements());
        return paginationResponseDto;
    }
}
