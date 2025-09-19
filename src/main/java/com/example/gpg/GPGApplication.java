package com.example.gpg;

import com.example.gpg.config.SecurityConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class GPGApplication {

    public static void main(String[] args) {
        SecurityConfig.initialize();
        SpringApplication.run(GPGApplication.class, args);
    }
}
