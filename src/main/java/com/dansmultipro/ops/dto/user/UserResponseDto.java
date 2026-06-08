package com.dansmultipro.ops.dto.user;

import java.util.UUID;

public class UserResponseDto {
    private final UUID id;
    private final String name;
    private final String email;
    private final Integer version;

    public UserResponseDto(UUID id, String name, String email, Integer version) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.version = version;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public Integer getVersion() {
        return version;
    }
}
