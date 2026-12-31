package com.realtimechat;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class RealtimeChatApplication {

	public static void main(String[] args) {
		SpringApplication.run(RealtimeChatApplication.class, args);
	}

}
