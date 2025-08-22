package br.com.igor.relatorio_dinamico;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig {
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**") // aplica em todos os endpoints
                        .allowedOriginPatterns("*") // aceita qualquer origem
                        .allowedMethods("*") // aceita qualquer método (GET, POST, PUT, DELETE, etc.)
                        .allowedHeaders("*") // aceita qualquer header
                        .allowCredentials(true); // se precisar permitir cookies/autenticação
            }
        };
    }
}
