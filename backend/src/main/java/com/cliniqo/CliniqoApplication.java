package com.cliniqo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class CliniqoApplication {
    public static void main(String[] args) {
        SpringApplication.run(CliniqoApplication.class, args);
    }
}
