package com.automation.reqres.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class ConfigReader {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = ConfigReader.class.getResourceAsStream("/config.properties")) {
            if (in == null) {
                throw new IllegalStateException("config.properties not found on the classpath");
            }
            PROPS.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read config.properties", e);
        }
    }

    private ConfigReader() { }

    // -Dkey=value on the command line overrides the file
    public static String get(String key) {
        return System.getProperty(key, PROPS.getProperty(key));
    }

    public static int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    // Secret: command line or environment variable only, never the file
    public static String apiKey() {
        String key = System.getProperty("reqres.key");
        if (key == null || key.isBlank()) {
            key = System.getenv("REQRES_API_KEY");
        }
        return (key == null || key.isBlank()) ? null : key;
    }
}