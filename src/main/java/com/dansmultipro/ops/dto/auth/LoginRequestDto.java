package com.dansmultipro.ops.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class LoginRequestDto {
    @Email(message = "Email is required")
    @Size(max = 100, message = "Please enter the correct email")
    private String email;

    @NotNull(message = "Password is required")
    @Size(max = 200, message = "Password length exceeds limit")
    private String password;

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
}
