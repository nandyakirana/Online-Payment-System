package com.dansmultipro.ops.service.impl;

import com.dansmultipro.ops.config.RabbitConfig;
import com.dansmultipro.ops.constant.Message;
import com.dansmultipro.ops.constant.PaymentStatusType;
import com.dansmultipro.ops.constant.RoleCode;
import com.dansmultipro.ops.dto.CommonResponseDto;
import com.dansmultipro.ops.dto.CreateResponseDto;
import com.dansmultipro.ops.dto.PaginationResponseDto;
import com.dansmultipro.ops.dto.payment.CreatePaymentRequestDto;
import com.dansmultipro.ops.dto.payment.PaymentResponseDto;
import com.dansmultipro.ops.exception.BadParameterException;
import com.dansmultipro.ops.exception.DataIntegrationException;
import com.dansmultipro.ops.exception.NotFoundException;
import com.dansmultipro.ops.model.*;
import com.dansmultipro.ops.pojo.MailPojo;
import com.dansmultipro.ops.repository.*;
import com.dansmultipro.ops.service.PaymentService;
import com.dansmultipro.ops.util.EmailUtil;
import com.dansmultipro.ops.util.RandomCodeUtil;
import jakarta.transaction.Transactional;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class PaymentServiceImpl extends BaseService implements PaymentService {
    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final PaymentGatewayRepository paymentGatewayRepository;
    private final PaymentStatusRepository paymentStatusRepository;
    private final HistoryRepository historyRepository;
    private final RabbitTemplate rabbitTemplate;
    private final EmailUtil emailUtil;

    public PaymentServiceImpl(PaymentRepository paymentRepository, UserRepository userRepository, ProductRepository productRepository, PaymentGatewayRepository paymentGatewayRepository, PaymentStatusRepository paymentStatusRepository, HistoryRepository historyRepository, RabbitTemplate rabbitTemplate, EmailUtil emailUtil) {
        this.paymentRepository = paymentRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.paymentGatewayRepository = paymentGatewayRepository;
        this.paymentStatusRepository = paymentStatusRepository;
        this.historyRepository = historyRepository;
        this.rabbitTemplate = rabbitTemplate;
        this.emailUtil = emailUtil;
    }

    @CacheEvict(value = "histories", allEntries = true)
    @Transactional(rollbackOn = Exception.class)
    @Override
    public CreateResponseDto create(CreatePaymentRequestDto request) {
        var customerId= principalService.getPrincipal().getId();
        User customer = userRepository.findById(UUID.fromString(customerId.toString()))
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        if (!customer.isActive()){
            throw new RuntimeException("Customer not verified");
        }

        Product product = productRepository.findById(UUID.fromString(request.getProductId()))
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (request.getAmount().compareTo(product.getMinimumAmount()) < 0){
            throw new RuntimeException("Amount below minimum purchase");
        }

        PaymentGateway gateway = paymentGatewayRepository.findById(UUID.fromString(request.getPaymentGatewayId()))
                .orElseThrow(() -> new RuntimeException("Payment gateway not found"));

        PaymentStatus status = paymentStatusRepository.findByStatus(PaymentStatusType.PROCESSING.name())
                .orElseThrow(() -> new RuntimeException("Payment status not found"));

        Payment payment = new Payment();
        payment.setTransactionNumber(RandomCodeUtil.generate(5));
        payment.setAmount(request.getAmount());
        payment.setAccountNumber(request.getAccountNumber());
        payment.setCustomer(customer);
        payment.setProduct(product);
        payment.setPaymentGateway(gateway);
        payment.setPaymentStatus(status);
        prepareCreate(payment);
        Payment paymentSaved = paymentRepository.save(payment);

        History history = new History();
        history.setPayment(payment);
        history.setStatus(status);
        prepareCreate(history);
        historyRepository.save(history);

        sendEmailCreate(paymentSaved,
                RabbitConfig.EMAIL_EX_CRT,
                RabbitConfig.EMAIL_ROUTING_KEY_CRT);
        return new CreateResponseDto(paymentSaved.getId(), Message.CREATE.getName());
    }

    private void sendEmailCreate(Payment payment, String exchange, String key){

        MailPojo pojo = new MailPojo(
                payment.getCustomer().getEmail(),
                payment.getTransactionNumber(),
                payment.getAmount(),
                payment.getAccountNumber(),
                payment.getPaymentStatus().getStatus(),
                payment.getCustomer().getName(),
                payment.getProduct().getName(),
                payment.getPaymentGateway().getName());

        rabbitTemplate.convertAndSend(exchange, key, pojo);
    }


    @RabbitListener(queues = RabbitConfig.EMAIL_QUEUE_CRT)
    public void receiveEmailCreate(MailPojo pojo){
        emailUtil.sendCreateTransactionEmail(pojo);
    }

    @Override
    public PaginationResponseDto<PaymentResponseDto> getAll(Integer page, Integer size) {
        if (page < 1 || size < 1){
            throw new BadParameterException("Page or size must greater than 0");
        }

        Pageable pageable = PageRequest.of(page -1, size);

        var principalId = principalService.getPrincipal().getId();
        User user = userRepository.findById(principalId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        String role = user.getRole().getCode();
        Page<Payment> payments = null;

        if (RoleCode.CUSTOMER.name().equals(role)) {
            payments = paymentRepository.findByCustomer(user, pageable);
        }

        if (RoleCode.GATEWAY.name().equals(role)) {
            payments = paymentRepository.findByPaymentGateway(user.getId(), pageable);
        }

        if (RoleCode.SA.name().equals(role)) {
            payments = paymentRepository.findAll(pageable);

        }

        List<PaymentResponseDto> responseDtoList = new ArrayList<>();
        for (Payment payment : payments){
            PaymentResponseDto dto = mapToResponse(payment);
            responseDtoList.add(dto);
        }

        PaginationResponseDto<PaymentResponseDto> paginationResponseDto =
                new PaginationResponseDto<>(responseDtoList, page, size, payments.getTotalElements());
        return paginationResponseDto;
    }

    @Override
    public PaymentResponseDto getById(String id) {
        Payment payment = paymentRepository.findById(UUID.fromString(id))
                .orElseThrow(() -> new RuntimeException("Payment not found"));
        return mapToResponse(payment);
    }

    @CacheEvict(value = "histories", allEntries = true)
    @Transactional(rollbackOn = Exception.class)
    @Override
    public CommonResponseDto update(String id, String status) {
        var paymentId = validateId(id);
        var payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        var paymentStatus = payment.getPaymentStatus().getStatus();
        if (!paymentStatus.equals(PaymentStatusType.PROCESSING.name())){
            throw new RuntimeException("Transaction is already processed");
        }

        switch(status){
            case "APPROVE" -> {
                PaymentStatus statusAcc = paymentStatusRepository.findByStatus(PaymentStatusType.APPROVE.name())
                                .orElseThrow(() -> new NotFoundException("Status not found"));
                payment.setPaymentStatus(statusAcc);
            }
            case "REJECT" -> {
                PaymentStatus statusReject = paymentStatusRepository.findByStatus(PaymentStatusType.REJECT.name())
                                .orElseThrow(() -> new NotFoundException("Status not found"));
                payment.setPaymentStatus(statusReject);
            }
            default -> throw new RuntimeException("Invalid action");
        }

        if (!payment.getVersion().equals(payment.getVersion())) {
            throw new DataIntegrationException("Request version does not match current data version");
        }

        var paymentUpdate = paymentRepository.saveAndFlush(payment);
        sendEmailUpdate(paymentUpdate,
                RabbitConfig.EMAIL_EX_UPT,
                RabbitConfig.EMAIL_ROUTING_KEY_UPT);
        return new CommonResponseDto(Message.UPDATE.getName());
    }

    private void sendEmailUpdate(Payment payment, String exchange, String key){
        var updateMailPojo = new MailPojo(
                payment.getCustomer().getEmail(),
                payment.getTransactionNumber(),
                payment.getAmount(),
                payment.getAccountNumber(),
                payment.getPaymentStatus().getStatus(),
                payment.getCustomer().getName(),
                payment.getProduct().getName(),
                payment.getPaymentGateway().getName());
        rabbitTemplate.convertAndSend(exchange, key, updateMailPojo);
    }

    @RabbitListener(queues = RabbitConfig.EMAIL_QUEUE_UPT)
    public void receiveEmailUpdate(MailPojo pojo){
        emailUtil.sendUpdateTransactionEmail(pojo);
    }

    private PaymentResponseDto mapToResponse(Payment payment){
        return new PaymentResponseDto(payment.getId(),
                payment.getTransactionNumber(),
                payment.getCustomer().getName(),
                payment.getProduct().getName(),
                payment.getAccountNumber(),
                payment.getPaymentGateway().getName(),
                payment.getAmount(),
                payment.getPaymentStatus().getStatus());
    }
}
