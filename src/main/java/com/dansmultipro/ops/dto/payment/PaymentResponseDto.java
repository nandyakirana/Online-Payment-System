package com.dansmultipro.ops.dto.payment;

import java.math.BigDecimal;
import java.util.UUID;

public class PaymentResponseDto {
    private final UUID id;
    private final String transactionNumber;
    private final String customer;
    private final String product;
    private final String accountNumber;
    private final String paymentGateway;
    private final BigDecimal amount;
    private final String status;

    public PaymentResponseDto(UUID id, String transactionNumber, String customer, String product, String accountNumber, String paymentGateway, BigDecimal amount, String status) {
        this.id = id;
        this.transactionNumber = transactionNumber;
        this.customer = customer;
        this.product = product;
        this.accountNumber = accountNumber;
        this.paymentGateway = paymentGateway;
        this.amount = amount;
        this.status = status;
    }

    public UUID getId() {
        return id;
    }

    public String getTransactionNumber() {
        return transactionNumber;
    }

    public String getCustomer() {
        return customer;
    }

    public String getProduct() {
        return product;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getPaymentGateway() {
        return paymentGateway;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getStatus() {
        return status;
    }
}
