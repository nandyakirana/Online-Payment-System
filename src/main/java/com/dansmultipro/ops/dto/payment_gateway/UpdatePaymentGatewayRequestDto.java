package com.dansmultipro.ops.dto.payment_gateway;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class UpdatePaymentGatewayRequestDto {
    @NotBlank(message = "Payment gateway code is required")
    @Size(max = 5, message = "Payment gateway code length is exceeds limit")
    private String code;

    @NotBlank(message = "Payment gateway name is required")
    @Size(max = 100, message = "Payment gateway name length is exceeds limit")
    private String name;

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

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }
}
