package com.techsupply.erp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class TechSupplyErpApplication {

    public static void main(String[] args) {
        SpringApplication.run(TechSupplyErpApplication.class, args);
    }
}
