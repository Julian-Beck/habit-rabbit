package org.example.habitrabbit.Configurations;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    /**
     * Configures Cross-Origin Resource Sharing (CORS) settings.
     * * <p>This configuration is essential for allowing the frontend application
     * (running on a different origin/port) to communicate with this backend API.
     * It defines which domains, HTTP methods and headers are permitted.</p>
     *
     * @param registry the {@link CorsRegistry} used to register CORS mappings
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/HTTP/CORS">MDN CORS Documentation</a>
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:3000") // adjust based on your front-end deployment
                .allowedMethods("POST", "GET", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true);
    }
}
