// com.management.user.exception.UsernameTakenException.java
package com.management.user.exception;

import lombok.Getter;

import java.util.List;

@Getter
public class UsernameTakenException extends RuntimeException {
    private final String username;
    private final List<String> suggestions;

    public UsernameTakenException(String username, List<String> suggestions) {
        super("Username already taken: " + username);
        this.username = username;
        this.suggestions = suggestions;
    }
}
