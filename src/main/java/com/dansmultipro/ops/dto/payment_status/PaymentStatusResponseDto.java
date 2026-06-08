package com.dansmultipro.ops.dto.payment_status;

import java.util.UUID;

public class PaymentStatusResponseDto {
    private final UUID id;
    private final String status;

    public PaymentStatusResponseDto(UUID id, String status) {
        this.id = id;
        this.status = status;
    }

    public UUID getId() {
        return id;
    }

    public String getStatus() {
        return status;
    }
}
