package com.asdp.dashboard;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class DashboardBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(DashboardBackendApplication.class, args);
    }
}
