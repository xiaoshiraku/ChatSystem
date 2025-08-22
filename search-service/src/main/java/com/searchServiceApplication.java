package com;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {"com.controller","com.listener", "com.reigistercenter","com.config","com.configcenter"})
public class searchServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(searchServiceApplication.class, args);
    }
}
