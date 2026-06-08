package com.dansmultipro.ops.dto.product;

import java.math.BigDecimal;
import java.util.UUID;

public class ProductResponseDto {
    private final UUID id;
    private final String code;
    private final String name;
    private final BigDecimal minimumAmount;
    private final Integer version;

    public ProductResponseDto(UUID id, String code, String name, BigDecimal minimumAmount, Integer version) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.minimumAmount = minimumAmount;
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

    public BigDecimal getMinimumAmount() {
        return minimumAmount;
    }

    public Integer getVersion() {
        return version;
    }
}
