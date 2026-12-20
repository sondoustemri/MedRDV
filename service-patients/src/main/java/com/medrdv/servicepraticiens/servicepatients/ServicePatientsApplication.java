package com.medrdv.servicepraticiens.servicepatients;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
@SpringBootApplication
@EnableScheduling
public class ServicePatientsApplication {
    public static void main(String[] args) {
        SpringApplication.run(ServicePatientsApplication.class, args);
    }
}