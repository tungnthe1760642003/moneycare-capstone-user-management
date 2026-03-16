package com.management.user.feign;


import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "authorization-service", url = "${authorization.service.url}") // e.g. http://auth-service:8081
public interface AuthorizationServiceClient {

    @GetMapping("/authorize/has-permission")
    Boolean hasPermission(@RequestParam("username") String username,
                          @RequestParam("permission") String permission);
}