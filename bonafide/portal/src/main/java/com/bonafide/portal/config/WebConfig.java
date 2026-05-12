package com.bonafide.portal.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**") // Allow all endpoints (/api/users, /api/requests, etc.)
                // Frontend dev / preview origins
                .allowedOrigins(
                        "http://localhost:8080",  // Vite dev server (configured in vite.config.ts)
                        "http://localhost:5173",  // Default Vite dev port (fallback)
                        "http://localhost:3000"   // CRA / other tools
                )
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") // Allow these commands
                .allowedHeaders("*")
                .allowCredentials(true);
    }
}