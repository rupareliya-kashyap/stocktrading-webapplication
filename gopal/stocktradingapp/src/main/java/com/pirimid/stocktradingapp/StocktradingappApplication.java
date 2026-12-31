package com.pirimid.stocktradingapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class StocktradingappApplication {

    public static void main(String[] args) {
        SpringApplication.run(StocktradingappApplication.class, args);
    }

}
