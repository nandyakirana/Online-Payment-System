package com.dansmultipro.ops.constant;

public enum Message {
    CREATE("Create success"),
    UPDATE("Update success"),
    DELETE("Delete success");

    private final String name;

    Message(String name){
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
