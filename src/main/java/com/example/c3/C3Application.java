package com.example.c3;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class C3Application {

    public static void main(String[] args) {
        SpringApplication.run(C3Application.class, args);
    }
}
