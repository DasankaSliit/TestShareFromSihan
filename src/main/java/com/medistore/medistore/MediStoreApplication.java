package com.medistore.medistore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling // <-- ensure scheduling is on globally
public class MediStoreApplication {
    public static void main(String[] args) {
        SpringApplication.run(MediStoreApplication.class, args);
    }
}

