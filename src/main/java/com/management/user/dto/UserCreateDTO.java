package com.management.user.dto;

import java.util.List;
public class UserCreateDTO {

    private String username;
    private String password;
    private String name;
    private String email;
    private List<String> roleNames;

    // Constructors, Getters, Setters
    public UserCreateDTO() {}

    public UserCreateDTO(String username, String password, String email, List<String> roleNames) {
        this.username = username;
        this.password = password;
        this.email = email;
        this.roleNames = roleNames;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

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

    public List<String> getRoleNames() {
        return roleNames;
    }

    public void setRoleNames(List<String> roleNames) {
        this.roleNames = roleNames;
    }
}
