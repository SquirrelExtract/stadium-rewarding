package com.example.stadium;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class StadiumRewardingApplication {
    public static void main(String[] args) {
        SpringApplication.run(StadiumRewardingApplication.class, args);
    }
}
