package com.medrdv.servicepraticiens;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
@SpringBootApplication
@EnableScheduling
public class ServicePraticiensApplication {
    public static void main(String[] args) {
        SpringApplication.run(ServicePraticiensApplication.class, args);
    }
}