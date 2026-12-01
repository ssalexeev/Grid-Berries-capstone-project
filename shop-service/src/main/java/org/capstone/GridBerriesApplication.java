package org.capstone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.openfeign.EnableFeignClients;


@SpringBootApplication
@EnableFeignClients(basePackages = {"org.capstone", "client"})
public class GridBerriesApplication {
    public static void main(String[] args) {
        SpringApplication.run(GridBerriesApplication.class, args);
    }
}
