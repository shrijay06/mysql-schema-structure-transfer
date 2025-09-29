package com.example;

import com.example.service.MySQLSchemaTransferService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class SchemaTransferApplication {

    public static void main(String[] args) {
        SpringApplication.run(SchemaTransferApplication.class, args);
    }

    @Bean
    CommandLineRunner run(MySQLSchemaTransferService service) {
        return args -> {
            // Step 1: Export schema to local file
            service.exportSchemaToFile();

            // Step 2: Import schema from local file to target DB
            service.importSchemaFromFile();
        };
    }
}