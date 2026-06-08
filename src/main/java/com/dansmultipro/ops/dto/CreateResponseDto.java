package com.dansmultipro.ops.dto;

import java.util.UUID;

public class CreateResponseDto {
    private final UUID id;
    private final String message;

    public CreateResponseDto(UUID id, String message) {
        this.id = id;
        this.message = message;
    }

    public UUID getId() {
        return id;
    }

    public String getMessage() {
        return message;
    }
}
