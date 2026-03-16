package com.management.user.service;
import com.management.user.feign.LoginClientOther;

import com.management.user.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LoginServiceOther {

    private final LoginClientOther userClient;

    public String login(String username, String password) {
        User user = new User();
        user.setUsername(username);
     //   user.setPassword(password);
        String userToken = userClient.login(user);
        return userToken;
    }
}
