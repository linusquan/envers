package com.example.hbenvers;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class HbEnversApplication {

    public static void main(String[] args) {
        SpringApplication.run(HbEnversApplication.class, args);
    }

}