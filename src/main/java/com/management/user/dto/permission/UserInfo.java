package com.management.user.dto.permission;

import java.util.List;

public class UserInfo {
    private Long id;
    private String username;
    private List<RoleInfo> roles;

    public UserInfo() {}

    public UserInfo(Long id, String username, List<RoleInfo> roles) {
        this.id = id;
        this.username = username;
        this.roles = roles;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public List<RoleInfo> getRoles() {
        return roles;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setRoles(List<RoleInfo> roles) {
        this.roles = roles;
    }
}

