package com.dansmultipro.ops.dto.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class UpdateUserRequestDto {
    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name length is exceeds limit")
    private String name;

    @Email(message = "Email is required")
    @Size(max = 100, message = "please enter the correct email")
    private String email;

    @NotNull(message = "Please refresh your page")
    private Integer version;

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

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }
}
