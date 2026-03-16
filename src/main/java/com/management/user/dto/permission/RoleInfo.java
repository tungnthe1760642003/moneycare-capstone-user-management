package com.management.user.dto.permission;

public class RoleInfo {
    private String name;

    public RoleInfo() {}

    public RoleInfo(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
