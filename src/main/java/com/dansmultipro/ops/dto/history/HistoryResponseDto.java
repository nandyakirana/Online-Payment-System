package com.dansmultipro.ops.dto.history;

import java.math.BigDecimal;
import java.util.UUID;

public class HistoryResponseDto {
    private UUID id;
    private String customerName;
    private String productName;
    private BigDecimal amount;
    private String status;

    public HistoryResponseDto() {
    }

    public HistoryResponseDto(UUID id, String customerName, String productName, BigDecimal amount, String status) {
        this.id = id;
        this.customerName = customerName;
        this.productName = productName;
        this.amount = amount;
        this.status = status;
    }

    public UUID getId() {
        return id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getProductName() {
        return productName;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getStatus() {
        return status;
    }
}
