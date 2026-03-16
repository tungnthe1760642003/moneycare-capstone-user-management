package com.management.user.dto;

import java.util.List;

public class UserListDTO {
    private Long id;
    private String username;
    private String email;
    private List<String> roles;
    private boolean active;
}
