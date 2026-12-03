package ua.fitness.storage;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Loads application configuration properties from classpath resources.
 */
public class AppConfig {

    private final Properties properties = new Properties();

    public AppConfig(String resourceName) {
        try (InputStream is = Thread.currentThread().getContextClassLoader().getResourceAsStream(resourceName)) {
            if (is == null) {
                throw new IllegalStateException("Configuration resource not found: " + resourceName);
            }
            properties.load(new InputStreamReader(is, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load configuration resource: " + resourceName, e);
        }
    }

    public AppConfig(Properties properties) {
        this.properties.putAll(properties);
    }

    /**
     * Retrieves a required property value by key.
     *
     * @param key property key
     * @return non-blank property value
     * @throws IllegalArgumentException if the key is missing or blank
     */
    public String getRequired(String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing required configuration key: " + key);
        }
        return value.trim();
    }

    /**
     * Resolves a required file path from configuration properties.
     *
     * @param key property key
     * @return resolved {@link Path}
     */
    public Path getRequiredPath(String key) {
        return Path.of(getRequired(key));
    }
}