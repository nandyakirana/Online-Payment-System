package com.dansmultipro.ops.service.unit;

import com.dansmultipro.ops.constant.Message;
import com.dansmultipro.ops.dto.CommonResponseDto;
import com.dansmultipro.ops.dto.CreateResponseDto;
import com.dansmultipro.ops.dto.PaginationResponseDto;
import com.dansmultipro.ops.dto.UpdateResponseDto;
import com.dansmultipro.ops.dto.payment_gateway.CreatePaymentGatewayRequestDto;
import com.dansmultipro.ops.dto.payment_gateway.PaymentGatewayResponseDto;
import com.dansmultipro.ops.dto.payment_gateway.UpdatePaymentGatewayRequestDto;
import com.dansmultipro.ops.model.PaymentGateway;
import com.dansmultipro.ops.pojo.AuthorizationPojo;
import com.dansmultipro.ops.repository.PaymentGatewayRepository;
import com.dansmultipro.ops.repository.PaymentGatewayUserRepository;
import com.dansmultipro.ops.service.PrincipalService;
import com.dansmultipro.ops.service.impl.PaymentGatewayServiceImpl;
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
public class PaymentGatewayServiceTest {
    @Mock
    private PaymentGatewayRepository paymentGatewayRepository;

    @Mock
    private PaymentGatewayUserRepository paymentGatewayUserRepository;

    @Mock
    private PrincipalService principalService;

    @InjectMocks
    private PaymentGatewayServiceImpl paymentGatewayService;

    @Test
    void shouldCreatePaymentGateway_whenDataValid() {
        paymentGatewayService.setPrincipalService(principalService);
        var auth = new AuthorizationPojo(UUID.randomUUID());
        Mockito.when(principalService.getPrincipal()).thenReturn(auth);

        var request = new CreatePaymentGatewayRequestDto();
        request.setCode("PG01");
        request.setName("OVO");

        UUID gatewayId = UUID.randomUUID();

        PaymentGateway savedGateway = new PaymentGateway();
        savedGateway.setId(gatewayId);

        Mockito.when(paymentGatewayRepository.existsByCode(request.getCode())).thenReturn(false);
        Mockito.when(paymentGatewayRepository.save(Mockito.any())).thenReturn(savedGateway);

        CreateResponseDto result = paymentGatewayService.create(request);

        Assertions.assertEquals(Message.CREATE.getName(), result.getMessage());

        Mockito.verify(paymentGatewayRepository, Mockito.atLeast(1)).save(Mockito.any());
    }

    @Test
    void shouldGetAllPaymentGateway(){
        Integer page = 1;
        Integer size = 10;

        var gateway1 = new PaymentGateway();
        gateway1.setId(UUID.randomUUID());
        gateway1.setCode("PG01");
        gateway1.setName("DANA");
        gateway1.setVersion(1);

        var gateway2 = new PaymentGateway();
        gateway2.setId(UUID.randomUUID());
        gateway2.setCode("PG02");
        gateway2.setName("GOPAY");
        gateway2.setVersion(1);

        List<PaymentGateway> gateways = List.of(gateway1,gateway2);
        Pageable pageable = PageRequest.of(page - 1, size);

        Page<PaymentGateway> gatewayPage = new PageImpl<>(gateways,pageable, gateways.size());

        Mockito.when(paymentGatewayRepository.findAll(pageable)).thenReturn(gatewayPage);

        PaginationResponseDto<PaymentGatewayResponseDto> result = paymentGatewayService.getAll(page, size);

        Assertions.assertEquals(2, result.getData().size());
        Assertions.assertEquals("PG01", result.getData().getFirst().getCode());
        Assertions.assertEquals("PG02", result.getData().get(1).getCode());

        Mockito.verify(paymentGatewayRepository, Mockito.atLeast(1)).findAll(pageable);
    }

    @Test
    void shouldGetPaymentGatewayById_whenValid() {
        var gatewayId = UUID.randomUUID();

        PaymentGateway gateway = new PaymentGateway();
        gateway.setId(gatewayId);
        gateway.setCode("PG01");
        gateway.setName("OVO");
        gateway.setVersion(1);

        Mockito.when(paymentGatewayRepository.findById(Mockito.any())).thenReturn(Optional.of(gateway));

        PaymentGatewayResponseDto result = paymentGatewayService.getById(gatewayId.toString());

        Assertions.assertEquals(gatewayId, result.getId());
        Assertions.assertEquals("OVO", result.getName());

        Mockito.verify(paymentGatewayRepository, Mockito.atLeast(1)).findById(gatewayId);
    }

    @Test
    void shouldUpdatePaymentGateway_whenDataValid() {
        var gatewayId = UUID.randomUUID();

        var request = new UpdatePaymentGatewayRequestDto();

        request.setCode("PG02");
        request.setName("OVO");
        request.setVersion(1);

        var gateway = new PaymentGateway();
        gateway.setId(gatewayId);
        gateway.setCode("PG01");
        gateway.setName("DANA");
        gateway.setVersion(1);

        Mockito.when(paymentGatewayRepository.findById(Mockito.any())).thenReturn(Optional.of(gateway));
        Mockito.when(paymentGatewayRepository.existsByCode(request.getCode())).thenReturn(false);
        Mockito.when(paymentGatewayRepository.saveAndFlush(Mockito.any())).thenReturn(gateway);

        UpdateResponseDto result = paymentGatewayService.update(gatewayId.toString(), request);

        Assertions.assertEquals(1, result.getVersion());
        Assertions.assertEquals(Message.UPDATE.getName(), result.getMessage());

        Mockito.verify(paymentGatewayRepository, Mockito.atLeast(1)).saveAndFlush(gateway);
    }

    @Test
    void shouldDeletePaymentGateway_whenDataValid() {
        var gatewayId = UUID.randomUUID();

        PaymentGateway gateway = new PaymentGateway();
        gateway.setId(gatewayId);
        gateway.setCode("PG01");
        gateway.setName("OVO");

        Mockito.when(paymentGatewayRepository.findById(Mockito.any())).thenReturn(Optional.of(gateway));
        Mockito.when(paymentGatewayUserRepository.existsByGateway(Mockito.any())).thenReturn(false);

        CommonResponseDto result = paymentGatewayService.delete(gatewayId.toString());

        Assertions.assertEquals(Message.DELETE.getName(), result.getMessage());

        Mockito.verify(paymentGatewayRepository, Mockito.atLeast(1)).delete(gateway);
    }
}
