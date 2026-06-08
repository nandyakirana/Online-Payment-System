package com.dansmultipro.ops.dto.auth;

import java.util.UUID;

public class LoginResponseDto {
    private final UUID id;
    private final String name;
    private final String role;
    private final String token;

    public LoginResponseDto(UUID id, String name, String role, String token) {
        this.id = id;
        this.name = name;
        this.role = role;
        this.token = token;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getRole() {
        return role;
    }

    public String getToken() {
        return token;
    }
}
