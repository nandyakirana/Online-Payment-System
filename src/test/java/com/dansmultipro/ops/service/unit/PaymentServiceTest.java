package com.dansmultipro.ops.service.unit;

import com.dansmultipro.ops.constant.Message;
import com.dansmultipro.ops.constant.PaymentStatusType;
import com.dansmultipro.ops.constant.RoleCode;
import com.dansmultipro.ops.dto.CreateResponseDto;
import com.dansmultipro.ops.dto.PaginationResponseDto;
import com.dansmultipro.ops.dto.payment.CreatePaymentRequestDto;
import com.dansmultipro.ops.dto.payment.PaymentResponseDto;
import com.dansmultipro.ops.model.*;
import com.dansmultipro.ops.pojo.AuthorizationPojo;
import com.dansmultipro.ops.repository.*;
import com.dansmultipro.ops.service.PrincipalService;
import com.dansmultipro.ops.service.impl.PaymentServiceImpl;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
public class PaymentServiceTest {
    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private PaymentGatewayRepository paymentGatewayRepository;

    @Mock
    private PaymentStatusRepository paymentStatusRepository;

    @Mock
    private HistoryRepository historyRepository;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @Mock
    private PrincipalService principalService;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    @Test
    void shouldCreatePayment_whenDataValid() {
        paymentService.setPrincipalService(principalService);

        var customerId = UUID.randomUUID();
        Mockito.when(principalService.getPrincipal())
                .thenReturn(new AuthorizationPojo(customerId));

        User customer = new User();
        customer.setId(customerId);
        customer.setName("customer1");
        customer.setEmail("cust1@mail.com");
        customer.setActive(true);

        Mockito.when(userRepository.findById(Mockito.any())).thenReturn(Optional.of(customer));

        Product product = new Product();
        product.setId(UUID.randomUUID());
        product.setName("Pulsa");
        product.setMinimumAmount(BigDecimal.valueOf(10000));

        Mockito.when(productRepository.findById(Mockito.any())).thenReturn(Optional.of(product));

        var gateway = new PaymentGateway();
        gateway.setId(UUID.randomUUID());
        gateway.setName("GOPAY");

        Mockito.when(paymentGatewayRepository.findById(Mockito.any())).thenReturn(Optional.of(gateway));

        PaymentStatus processing = new PaymentStatus();
        processing.setStatus(PaymentStatusType.PROCESSING.name());

        Mockito.when(paymentStatusRepository.findByStatus(PaymentStatusType.PROCESSING.name()))
                .thenReturn(Optional.of(processing));

        var request = new CreatePaymentRequestDto();
        request.setProductId(product.getId().toString());
        request.setPaymentGatewayId(gateway.getId().toString());
        request.setAmount(BigDecimal.valueOf(50000));
        request.setAccountNumber("123456");

        var savedPayment = new Payment();
        savedPayment.setId(UUID.randomUUID());
        savedPayment.setCustomer(customer);
        savedPayment.setProduct(product);
        savedPayment.setPaymentGateway(gateway);
        savedPayment.setPaymentStatus(processing);

        Mockito.when(paymentRepository.save(Mockito.any())).thenReturn(savedPayment);

        CreateResponseDto result = paymentService.create(request);

        Assertions.assertEquals(Message.CREATE.getName(), result.getMessage());

        Mockito.verify(paymentRepository, Mockito.atLeast(1)).save(Mockito.any());
        Mockito.verify(historyRepository, Mockito.atLeast(1)).save(Mockito.any());
    }

    @Test
    void shouldGetAllPayment_whenRoleCustomer() {
        Integer page = 1;
        Integer size = 10;

        paymentService.setPrincipalService(principalService);
        var auth = new AuthorizationPojo(UUID.randomUUID());
        Mockito.when(principalService.getPrincipal()).thenReturn(auth);

        var role = new Role();
        role.setCode(RoleCode.CUSTOMER.name());

        User user = new User();
        user.setId(auth.getId());
        user.setRole(role);

        Mockito.when(userRepository.findById(Mockito.any())).thenReturn(Optional.of(user));

        var product = new Product();
        product.setName("Pulsa");

        var gateway = new PaymentGateway();
        gateway.setName("Token Listik");

        var status = new PaymentStatus();
        status.setStatus(PaymentStatusType.PROCESSING.name());

        var payment = new Payment();
        payment.setId(UUID.randomUUID());
        payment.setCustomer(user);
        payment.setProduct(product);
        payment.setPaymentGateway(gateway);
        payment.setPaymentStatus(status);
        payment.setAccountNumber("123");

        Pageable pageable = PageRequest.of(page - 1, size);
        Page<Payment> pageData = new PageImpl<>(List.of(payment), pageable, 1);

        Mockito.when(paymentRepository.findByCustomer(user, pageable)).thenReturn(pageData);

        PaginationResponseDto<PaymentResponseDto> result = paymentService.getAll(page, size);

        Assertions.assertEquals(1, result.getData().size());

        Mockito.verify(paymentRepository, Mockito.atLeast(1)).findByCustomer(user, pageable);
    }

    @Test
    void shouldGetPaymentById_whenValid() {
        var product = new Product();
        product.setName("Pulsa");

        var gateway = new PaymentGateway();
        gateway.setName("Token Listrik");

        var status = new PaymentStatus();
        status.setStatus(PaymentStatusType.PROCESSING.name());

        var user = new User();
        user.setName("Andi");

        var payment = new Payment();
        payment.setId(UUID.randomUUID());
        payment.setCustomer(user);
        payment.setProduct(product);
        payment.setPaymentGateway(gateway);
        payment.setPaymentStatus(status);
        payment.setAccountNumber("123");

        Mockito.when(paymentRepository.findById(Mockito.any())).thenReturn(Optional.of(payment));

        PaymentResponseDto result = paymentService.getById(payment.getId().toString());

        Assertions.assertEquals(payment.getId(), result.getId());

        Mockito.verify(paymentRepository, Mockito.atLeast(1)).findById(payment.getId());
    }
}
