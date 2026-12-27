package com.ems;

import com.ems.config.DatabaseUrl;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class EmsApplication {
    public static void main(String[] args) {
        String databaseUrl = System.getenv("DATABASE_URL");
        if (databaseUrl != null && !databaseUrl.isBlank()) {
            DatabaseUrl.toSpringProperties(databaseUrl.trim()).forEach(System::setProperty);
        }
        SpringApplication.run(EmsApplication.class, args);
    }
}
