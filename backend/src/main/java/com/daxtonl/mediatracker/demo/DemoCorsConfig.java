package com.daxtonl.mediatracker.demo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// Lets the demo frontend, hosted on its own address, call the API.
// Not needed locally or with Docker Compose, where both share one address.
@Configuration
@Profile("demo")
public class DemoCorsConfig implements WebMvcConfigurer {
    private final String[] allowedOrigins;

    public DemoCorsConfig(@Value("${mediatracker.demo.allowed-origins}") String[] allowedOrigins) {
        this.allowedOrigins = allowedOrigins;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(allowedOrigins)
                .allowedMethods("GET", "POST", "PATCH", "DELETE");
    }
}
