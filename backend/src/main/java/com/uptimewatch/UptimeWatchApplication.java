package com.uptimewatch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class UptimeWatchApplication {

    public static void main(String[] args) {
        SpringApplication.run(UptimeWatchApplication.class, args);
    }
}
