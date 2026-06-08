package com.dansmultipro.ops.pojo;

import java.util.UUID;

public class AuthorizationPojo {
    private UUID id;

    public AuthorizationPojo(UUID id) {
        this.id = id;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }
}
