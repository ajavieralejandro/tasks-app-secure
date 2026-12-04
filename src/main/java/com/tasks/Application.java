package com.tasks;

import java.util.HashMap;
import java.util.Map;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

import com.tasks.business.JwtUtility;
import io.jsonwebtoken.Claims;

@SpringBootApplication
public class Application {

    public static void main(String[] args) {
        // 1. Arranca Spring primero para que cargue application.properties e inyecte @Value
        ConfigurableApplicationContext context = SpringApplication.run(Application.class, args);

        // 2. Obtén el servicio gestionado por Spring (NO uses new JwtUtility())
        JwtUtility jwtUtility = context.getBean(JwtUtility.class);

        Map<String, String> metadata = new HashMap<String, String>();
        metadata.put("id", "1xdf100");
        metadata.put("role", "ROLE_ADMIN");
        int validityInterval = 24 * 60 * 60 * 1000; // 1 day validity

        String token = jwtUtility.generateToken(metadata, "adminUser", validityInterval);
        System.out.println("JWT Token: " + token);

        Claims claims = jwtUtility.extractAllClaims(token);

        System.out.println("Subject: " + claims.getSubject());
        System.out.println("Extras: " + claims.keySet());
    }
}