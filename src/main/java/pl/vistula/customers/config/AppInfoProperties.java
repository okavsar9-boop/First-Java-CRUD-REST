package pl.vistula.customers.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Values from the "app.*" keys in application.properties. */
@ConfigurationProperties(prefix = "app")
public record AppInfoProperties(String studentId, String name, String version) {
}
