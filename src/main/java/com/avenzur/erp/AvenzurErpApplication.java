package com.avenzur.erp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@SpringBootApplication(exclude = FlywayAutoConfiguration.class)
@EnableRetry
@EnableMethodSecurity
public class AvenzurErpApplication {

    public static void main(String[] args) {
        SpringApplication.run(AvenzurErpApplication.class, args);
    }
}
