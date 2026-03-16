package com.management.user;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

import java.util.TimeZone;

@SpringBootApplication
@EnableFeignClients
public class UserApplication {

	public static void main(String[] args) {
		SpringApplication.run(UserApplication.class, args);
		 System.out.println("✅ Timezone set to: " + TimeZone.getDefault().getID());
        System.out.println("✅ Now using OffsetDateTime with Vietnam timezone!");
	}

}
