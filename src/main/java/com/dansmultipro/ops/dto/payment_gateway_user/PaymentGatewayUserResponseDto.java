package com.dansmultipro.ops.dto.payment_gateway_user;

import java.util.UUID;

public class PaymentGatewayUserResponseDto {
    private final UUID id;
    private final String name;
    private final String email;
    private final String paymentGatewayName;
    private final Integer version;

    public PaymentGatewayUserResponseDto(UUID id, String name, String email, String paymentGatewayName, Integer version) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.paymentGatewayName = paymentGatewayName;
        this.version = version;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPaymentGatewayName() {
        return paymentGatewayName;
    }

    public Integer getVersion() {
        return version;
    }
}
