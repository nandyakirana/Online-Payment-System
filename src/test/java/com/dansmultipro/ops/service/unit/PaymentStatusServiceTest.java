package com.dansmultipro.ops.service.unit;

import com.dansmultipro.ops.dto.PaginationResponseDto;
import com.dansmultipro.ops.dto.payment_status.PaymentStatusResponseDto;
import com.dansmultipro.ops.model.PaymentStatus;
import com.dansmultipro.ops.repository.PaymentStatusRepository;
import com.dansmultipro.ops.service.impl.PaymentStatusImpl;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
public class PaymentStatusServiceTest {
    @Mock
    private PaymentStatusRepository paymentStatusRepository;

    @InjectMocks
    private PaymentStatusImpl paymentStatus;

    @Test
    void shouldGetAllPaymentStatus(){
        Integer page = 1;
        Integer size = 10;

        var status1 = new PaymentStatus();
        status1.setId(UUID.randomUUID());
        status1.setStatus("APPROVE");

        var status2 = new PaymentStatus();
        status2.setId(UUID.randomUUID());
        status2.setStatus("REJECT");

        List<PaymentStatus> statusList = List.of(status1, status2);

        Pageable pageable = PageRequest.of(page - 1, size);

        Page<PaymentStatus> statusPage = new PageImpl<>(statusList, pageable, statusList.size());

        Mockito.when(paymentStatusRepository.findAll(pageable)).thenReturn(statusPage);

        PaginationResponseDto<PaymentStatusResponseDto> result = paymentStatus.getAll(page, size);

        Assertions.assertEquals(2, result.getData().size());
        Assertions.assertEquals("APPROVE", result.getData().getFirst().getStatus());
        Assertions.assertEquals("REJECT", result.getData().get(1).getStatus());

        Mockito.verify(paymentStatusRepository, Mockito.atLeast(1)).findAll(pageable);
    }

    @Test
    void shouldGetPaymentStatusById_whenValid(){
        var statusId = UUID.randomUUID();

        var status = new PaymentStatus();
        status.setId(statusId);
        status.setStatus("APPROVE");

        Mockito.when(paymentStatusRepository.findById(Mockito.any())).thenReturn(Optional.of(status));

        PaymentStatusResponseDto result = paymentStatus.getById(statusId.toString());

        Assertions.assertEquals(statusId, result.getId());
        Assertions.assertEquals("APPROVE", result.getStatus());

        Mockito.verify(paymentStatusRepository, Mockito.atLeast(1)).findById(statusId);
    }
}
