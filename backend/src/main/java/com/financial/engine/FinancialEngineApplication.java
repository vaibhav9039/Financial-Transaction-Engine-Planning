package com.financial.engine;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class FinancialEngineApplication {

    public static void main(String[] args) {
        SpringApplication.run(FinancialEngineApplication.class, args);
    }
}
