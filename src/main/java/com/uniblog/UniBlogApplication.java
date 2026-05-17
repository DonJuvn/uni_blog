package com.uniblog;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class UniBlogApplication {

    public static void main(String[] args) {
        SpringApplication.run(UniBlogApplication.class, args);
    }
}
