package org.example.habitrabbit.Configurations;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration properties for the 'demo' namespace.
 * <p>
 * This class maps properties defined in application configuration files
 * (e.g., application.properties) with the prefix "demo" to Java fields.
 * </p>
 */
@Setter
@Getter
@Component
@ConfigurationProperties(prefix = "demo")
public class DemoProperties {

    private boolean enabled;

}
