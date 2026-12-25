package com.evoting;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class EvotingBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(EvotingBackendApplication.class, args);
    }
}