package com.eligetunumero.web.common.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.stream.Stream;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Value("${app.frontend-url}")
    private String frontendUrl;

    @Override
    public void addCorsMappings(CorsRegistry registry) {

        String[] origenes = Stream.of(
                        "https://eligetunumerofrontend.eligetunumero.workers.dev", frontendUrl.replaceAll("/+$", ""),
                        "https://www.eligetunumero.com", frontendUrl.replaceAll("/+$", "")
                )
                .distinct()
                .toArray(String[]::new);

        registry.addMapping("/**")
                .allowedOrigins(origenes)
                .allowedMethods("*")
                .allowedHeaders("*");
    }
}
