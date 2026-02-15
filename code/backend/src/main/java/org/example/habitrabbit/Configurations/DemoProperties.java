package org.example.habitrabbit.Configurations;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration properties mapped from the {@code demo.*} namespace.
 *
 * <p>
 * This class binds values defined in application configuration files
 * (e.g., {@code application.properties} / {@code application.yml}) with the prefix {@code demo}
 * to Java fields.
 * </p>
 */
@Setter
@Getter
@Component
@ConfigurationProperties(prefix = "demo")
public class DemoProperties {

    /**
     * Feature toggle for demo-related functionality.
     *
     * <p>Maps to {@code demo.enabled}.</p>
     */
    private boolean enabled;
}
