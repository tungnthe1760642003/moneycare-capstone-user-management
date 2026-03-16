package com.management.user.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "authentication-service", url = "${auth.service.url}") // e.g. http://auth-service:8081
public interface AuthServiceClient {

    @PostMapping("/auth/validate")
    ResponseEntity<Void> validateToken(@RequestHeader("Authorization") String token);
}