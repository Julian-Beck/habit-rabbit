package org.example.habitrabbit.Configurations;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration properties for the 'demo' namespace.
 * <p>
 * This class maps properties defined in application configuration files
 * (e.g., application.properties) with the prefix "demo" to Java fields.
 * </p>
 */
@Component
@ConfigurationProperties(prefix = "demo")
public class DemoProperties {

    // Flag to enable or disable the demo feature.
    private boolean enabled;

    public boolean isEnabled() {
        return enabled;
    }

    // Automatically called when app starts and sets enabled as value in application.properties
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
