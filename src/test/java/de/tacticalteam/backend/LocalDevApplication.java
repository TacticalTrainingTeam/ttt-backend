package de.tacticalteam.backend;

import org.springframework.boot.SpringApplication;

public class LocalDevApplication {

    static void main(String[] args) {
        SpringApplication.from(Application::main)
            .with(TestcontainersConfiguration.class)
            .run(args);
    }
}
