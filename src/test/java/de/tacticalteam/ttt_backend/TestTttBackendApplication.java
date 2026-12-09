package de.tacticalteam.ttt_backend;

import org.springframework.boot.SpringApplication;

public class TestTttBackendApplication {

    public static void main(String[] args) {
        SpringApplication.from(TttBackendApplication::main)
            .withAdditionalProfiles("local")
            .run(args);
    }
}
