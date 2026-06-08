package com.dansmultipro.ops.dto.product;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class UpdateProductRequestDto {
    @NotBlank(message = "Product code is required")
    @Size(max = 5, message = "Product code length is exceeds limit")
    private String code;

    @NotBlank(message = "Product name is required")
    @Size(max = 100, message = "Product name length is exceeds limit")
    private String name;

    @NotNull(message = "Minimum amount is required")
    private BigDecimal minimumAmount;

    @NotNull(message = "Please refresh your page")
    private Integer version;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getMinimumAmount() {
        return minimumAmount;
    }

    public void setMinimumAmount(BigDecimal minimumAmount) {
        this.minimumAmount = minimumAmount;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }
}
