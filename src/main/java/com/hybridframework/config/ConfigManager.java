package com.hybridframework.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Loads config.properties once and exposes typed accessors.
 * System properties (-Dkey=value) override file values, so CI can
 * switch platform/browser without editing the file.
 */
public final class ConfigManager {

    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream in = ConfigManager.class.getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (in == null) {
                throw new IllegalStateException("config.properties not found on classpath");
            }
            PROPERTIES.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load config.properties", e);
        }
    }

    private ConfigManager() {
    }

    public static String get(String key) {
        return System.getProperty(key, PROPERTIES.getProperty(key));
    }

    public static String get(String key, String fallback) {
        String value = get(key);
        return value != null ? value : fallback;
    }

    public static boolean getBoolean(String key, boolean fallback) {
        String value = get(key);
        return value != null ? Boolean.parseBoolean(value) : fallback;
    }
}
