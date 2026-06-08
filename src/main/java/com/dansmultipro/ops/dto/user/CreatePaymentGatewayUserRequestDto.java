package com.dansmultipro.ops.dto.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CreatePaymentGatewayUserRequestDto {
    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name length is exceeds limit")
    private String name;

    @Email(message = "email required")
    @Size(max = 100, message = "please enter the correct email")
    private String email;

    @NotNull(message = "password required")
    @Size(max = 200, message = "password length exceeds limit")
    private String password;

    @NotBlank(message = "Payment gateway is required")
    private String paymentGatewayId;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPaymentGatewayId() {
        return paymentGatewayId;
    }

    public void setPaymentGatewayId(String paymentGatewayId) {
        this.paymentGatewayId = paymentGatewayId;
    }
}
