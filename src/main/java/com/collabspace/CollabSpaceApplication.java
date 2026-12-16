package com.collabspace;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CollabSpaceApplication {
    public static void main(String[] args) {
        SpringApplication.run(CollabSpaceApplication.class, args);
    }
}
