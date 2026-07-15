package com.campus.rajni.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

// Loads config.properties once from the classpath
public class PropertiesLoader {

    private static final Properties PROPERTIES = new Properties();

    // Runs exactly once, the first time PropertiesLoader is referenced.
    static {
        try (InputStream in = PropertiesLoader.class.getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (in == null) {
                throw new IllegalStateException("config.properties not found on classpath");
            }
            PROPERTIES.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load config.properties", e);
        }
    }

    // Looks up a config value, letting an environment variable override
    public static String getProperty(String key) {
        String envKey = key.toUpperCase().replace('.', '_').replace('-', '_');
        String envVal = System.getenv(envKey);
        if (envVal != null && !envVal.isBlank()) {
            return envVal;
        }
        return PROPERTIES.getProperty(key);
    }

    public static int getIntProperty(String key, int defaultValue) {
        String val = getProperty(key);
        return val == null ? defaultValue : Integer.parseInt(val);
    }

    // Same idea as getIntProperty, but for longer values like
    // jwt.expiration-ms where int would overflow for large millisecond counts.
    public static long getLongProperty(String key, long defaultValue) {
        String val = getProperty(key);
        return val == null ? defaultValue : Long.parseLong(val);
    }
}