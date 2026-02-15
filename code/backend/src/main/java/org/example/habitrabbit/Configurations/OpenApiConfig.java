package org.example.habitrabbit.Configurations;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring configuration class for OpenAPI documentation.
 *
 * <p>
 * Defines the metadata (title, description, version, license)
 * for the generated OpenAPI specification used by Swagger UI.
 * </p>
 */
@Configuration
public class OpenApiConfig {

    /**
     * Creates the OpenAPI bean containing general API metadata.
     *
     * @return configured {@link OpenAPI} instance with project information
     */
    @Bean
    public OpenAPI habitRabbitOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("HabitRabbit API")
                        .description("Backend documentation for the HabitRabbit application.")
                        .version("v1.0.0")
                        .license(new License().name("Apache 2.0")));
    }
}
