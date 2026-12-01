package org.capstone.promotionsservice;

import org.springframework.boot.SpringApplication;

public class TestPromotionsServiceApplication {

    public static void main(String[] args) {
        SpringApplication.from(PromotionsServiceApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
