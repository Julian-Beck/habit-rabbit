package org.example.habitrabbit.Configurations;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    /**
     * Configures the metadata for the Swagger UI.
     * @return an {@link OpenAPI} definition with project info.
     * <p>The interactive API documentation is available at:
     * <a href="http://localhost:8080/swagger-ui/index.html">Swagger UI</a></p>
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