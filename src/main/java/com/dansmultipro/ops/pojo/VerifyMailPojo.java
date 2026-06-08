package com.dansmultipro.ops.pojo;

import com.dansmultipro.ops.model.User;

public class VerifyMailPojo {
    private User user;
    private String linkCode;

    public VerifyMailPojo(User user, String linkCode) {
        this.user = user;
        this.linkCode = linkCode;
    }

    public User getUser() {
        return user;
    }

    public String getLinkCode() {
        return linkCode;
    }
}
