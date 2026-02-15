package org.example.habitrabbit.Configurations;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring Web configuration for custom MVC settings.
 *
 * <p>
 * Currently configures Cross-Origin Resource Sharing (CORS)
 * to allow frontend applications running on a different origin
 * to access the backend API.
 * </p>
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /**
     * Registers CORS mappings for the application.
     *
     * <p>
     * Allows requests from the configured frontend origin
     * to access endpoints under {@code /api/**} with the specified
     * HTTP methods and headers.
     * </p>
     *
     * @param registry the {@link CorsRegistry} used to define CORS rules
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:3000") // adjust for production deployment
                .allowedMethods("POST", "GET", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true);
    }
}
