package com.dansmultipro.ops.dto.payment_gateway;

import java.util.UUID;

public class PaymentGatewayResponseDto {
    private final UUID id;
    private final String code;
    private final String name;
    private final Integer version;

    public PaymentGatewayResponseDto(UUID id, String code, String name, Integer version) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.version = version;
    }

    public UUID getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public Integer getVersion() {
        return version;
    }
}
