package com.dansmultipro.ops.service.unit;

import com.dansmultipro.ops.constant.RoleCode;
import com.dansmultipro.ops.dto.PaginationResponseDto;
import com.dansmultipro.ops.dto.history.HistoryResponseDto;
import com.dansmultipro.ops.model.*;
import com.dansmultipro.ops.pojo.AuthorizationPojo;
import com.dansmultipro.ops.repository.HistoryRepository;
import com.dansmultipro.ops.repository.PaymentGatewayUserRepository;
import com.dansmultipro.ops.repository.UserRepository;
import com.dansmultipro.ops.service.PrincipalService;
import com.dansmultipro.ops.service.impl.HistoryServiceImpl;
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

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
public class HistoryServiceTest {
    @Mock
    private HistoryRepository historyRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PaymentGatewayUserRepository paymentGatewayUserRepository;

    @Mock
    private PrincipalService principalService;

    @InjectMocks
    private HistoryServiceImpl historyService;

    @Test
    void shouldGetAllHistory_WhenRoleIsCustomer() {
        Integer page = 1;
        Integer size = 10;

        historyService.setPrincipalService(principalService);
        var auth = new AuthorizationPojo(UUID.randomUUID());
        Mockito.when(principalService.getPrincipal()).thenReturn(auth);

        var role = new Role();
        role.setCode(RoleCode.CUSTOMER.name());

        var userId = UUID.randomUUID();
        User user = new User();
        user.setId(userId);
        user.setRole(role);

        Mockito.when(userRepository.findById(Mockito.any())).thenReturn(Optional.of(user));

        User customer = new User();
        customer.setName("Andi");

        Product product = new Product();
        product.setName("Pulsa");

        Payment payment1 = new Payment();
        payment1.setCustomer(customer);
        payment1.setProduct(product);
        payment1.setAmount(BigDecimal.valueOf(50000));

        Payment payment2 = new Payment();
        payment2.setCustomer(customer);
        payment2.setProduct(product);
        payment2.setAmount(BigDecimal.valueOf(100000));

        PaymentStatus status = new PaymentStatus();
        status.setStatus("APPROVE");

        History history1 = new History();
        history1.setId(UUID.randomUUID());
        history1.setPayment(payment1);
        history1.setStatus(status);

        History history2 = new History();
        history2.setId(UUID.randomUUID());
        history2.setPayment(payment2);
        history2.setStatus(status);

        List<History> histories = List.of(history1, history2);

        Page<History> pageResult = new PageImpl<>(histories, PageRequest.of(0, size), histories.size());

        Mockito.when(historyRepository.findByPayment_Customer(
                        Mockito.eq(user), Mockito.any())).thenReturn(pageResult);

        var result = historyService.getAll(page, size);

        Assertions.assertEquals(2, result.getData().size());
        Assertions.assertEquals(page, result.getPage());
        Assertions.assertEquals(size, result.getSize());

        Mockito.verify(historyRepository).findByPayment_Customer(
                        Mockito.eq(user), Mockito.any());
    }

    @Test
    void shouldGetAllHistory_WhenRoleIsGateway() {
        Integer page = 1;
        Integer size = 10;

        UUID userId = UUID.randomUUID();

        AuthorizationPojo principal = new AuthorizationPojo(userId);
        Mockito.when(principalService.getPrincipal()).thenReturn(principal);
        historyService.setPrincipalService(principalService);

        Role role = new Role();
        role.setCode(RoleCode.GATEWAY.name());

        User gatewayUser = new User();
        gatewayUser.setId(userId);
        gatewayUser.setRole(role);

        Mockito.when(userRepository.findById(userId)).thenReturn(Optional.of(gatewayUser));

        User customer = new User();
        customer.setId(UUID.randomUUID());
        customer.setName("Andi");

        Product product = new Product();
        product.setName("Pulsa");

        Payment payment = new Payment();
        payment.setCustomer(customer);
        payment.setProduct(product);

        PaymentStatus status = new PaymentStatus();
        status.setStatus("APPROVE");

        History history1 = new History();
        history1.setId(UUID.randomUUID());
        history1.setPayment(payment);
        history1.setStatus(status);

        History history2 = new History();
        history2.setId(UUID.randomUUID());
        history2.setPayment(payment);
        history2.setStatus(status);

        List<History> histories = List.of(history1, history2);

        Page<History> pageResult = new PageImpl<>(
                histories, PageRequest.of(page - 1, size),
                histories.size());

        Mockito.when(
                historyRepository.findByPaymentGatewayUser(
                        Mockito.eq(userId),
                        Mockito.any())).thenReturn(pageResult);

        var result = historyService.getAll(page, size);

        Assertions.assertEquals(2, result.getData().size());
        Assertions.assertEquals(page, result.getPage());
        Assertions.assertEquals(size, result.getSize());

        Mockito.verify(historyRepository, Mockito.atLeast(1)).findByPaymentGatewayUser(Mockito.eq(userId),
                        Mockito.any());

        Mockito.verify(historyRepository, Mockito.never()).findAll();
    }

    @Test
    void shouldGetAllHistory_WhenRoleIsSA() {
        Integer page = 1;
        Integer size = 10;

        UUID userId = UUID.randomUUID();

        AuthorizationPojo principal = new AuthorizationPojo(userId);
        Mockito.when(principalService.getPrincipal()).thenReturn(principal);
        historyService.setPrincipalService(principalService);

        var role = new Role();
        role.setCode(RoleCode.SA.name());

        User user = new User();
        user.setId(userId);
        user.setName("Customer 1");
        user.setRole(role);

        Mockito.when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        Product product = new Product();
        product.setName("Pulsa");

        Payment payment = new Payment();
        payment.setCustomer(user);
        payment.setProduct(product);

        var status = new PaymentStatus();
        status.setStatus("APPROVE");

        History history1 = new History();
        history1.setId(UUID.randomUUID());
        history1.setPayment(payment);
        history1.setStatus(status);

        History history2 = new History();
        history2.setId(UUID.randomUUID());
        history2.setPayment(payment);
        history2.setStatus(status);

        List<History> histories = List.of(history1, history2);

        Page<History> pageResult = new PageImpl<>(
                        histories,
                        PageRequest.of(0, size),
                        histories.size());

        Mockito.when(historyRepository.findAll(Mockito.any(Pageable.class)))
                .thenReturn(pageResult);

        PaginationResponseDto<HistoryResponseDto> result = historyService.getAll(page, size);

        Assertions.assertEquals(2, result.getData().size());
        Assertions.assertEquals(page, result.getPage());
        Assertions.assertEquals(size, result.getSize());
        Assertions.assertEquals(2, result.getData().size());

        Mockito.verify(historyRepository).findAll(Mockito.any(Pageable.class));

        Mockito.verify(historyRepository, Mockito.never()).findByPaymentGatewayUser(
                        Mockito.any(), Mockito.any(Pageable.class));
    }
}

