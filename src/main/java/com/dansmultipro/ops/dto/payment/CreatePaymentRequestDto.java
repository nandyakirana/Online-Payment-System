package com.dansmultipro.ops.dto.payment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class CreatePaymentRequestDto {
    @NotNull(message = "Amount is required")
    private BigDecimal amount;

    @NotBlank(message = "Account number is required")
    @Size(max = 20, message = "Account number is exceeds limit")
    private String accountNumber;

    @NotBlank(message = "Product is required")
    private String productId;

    @NotBlank(message = "Payment gateway is required")
    private String paymentGatewayId;

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getPaymentGatewayId() {
        return paymentGatewayId;
    }

    public void setPaymentGatewayId(String paymentGatewayId) {
        this.paymentGatewayId = paymentGatewayId;
    }
}
