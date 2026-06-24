package com.crewhub.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CrewhubApplication {
    public static void main(String[] args) {
        SpringApplication.run(CrewhubApplication.class, args);
    }
}
