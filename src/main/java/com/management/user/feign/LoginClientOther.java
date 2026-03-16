package com.management.user.feign;

import com.management.user.model.User;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "user-service", url = "http://localhost:8888")
public interface LoginClientOther {

    @GetMapping("/login")
    String login(@RequestBody User request);
}
