package com.management.user.repository.view;

import java.util.UUID;

public interface UserHeaderView {
    UUID getId();
    String getAvatarUrl();
    String getUsername();
    String getFirstName();
    String getLastName();
    String getGender();
}
