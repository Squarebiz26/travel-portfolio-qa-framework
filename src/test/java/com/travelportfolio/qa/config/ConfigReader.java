package com.travelportfolio.qa.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Loads config.properties once and exposes typed accessors.
 *
 * Resolution order lets CI override values without touching the file:
 *   1. -Dconfig.file=/path/to/other.properties (system property)
 *   2. classpath:config.properties (default, checked into resources)
 */
public final class ConfigReader {

    private static final Properties PROPERTIES = new Properties();

    static {
        load();
    }

    private ConfigReader() {
    }

    private static void load() {
        String overridePath = System.getProperty("config.file");
        try {
            if (overridePath != null && !overridePath.isBlank()) {
                try (InputStream in = new java.io.FileInputStream(overridePath)) {
                    PROPERTIES.load(in);
                }
            } else {
                try (InputStream in = ConfigReader.class.getClassLoader()
                        .getResourceAsStream("config.properties")) {
                    if (in == null) {
                        throw new IllegalStateException("config.properties not found on classpath");
                    }
                    PROPERTIES.load(in);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load configuration", e);
        }
    }

    public static String get(String key) {
        // Allow environment variables to override file values, e.g. for CI secrets:
        // DB_PASSWORD env var overrides db.password
        String envOverride = System.getenv(key.toUpperCase().replace('.', '_'));
        if (envOverride != null && !envOverride.isBlank()) {
            return envOverride;
        }
        String value = PROPERTIES.getProperty(key);
        if (value == null) {
            throw new IllegalArgumentException("Missing config key: " + key);
        }
        return value;
    }

    public static String get(String key, String defaultValue) {
        try {
            return get(key);
        } catch (IllegalArgumentException e) {
            return defaultValue;
        }
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        return Boolean.parseBoolean(get(key, String.valueOf(defaultValue)));
    }

    public static int getInt(String key, int defaultValue) {
        return Integer.parseInt(get(key, String.valueOf(defaultValue)));
    }

    /**
     * Parses db.linked.tables="bookings:user_id,payments:user_id" into
     * a list of [tableName, foreignKeyColumn] pairs.
     */
    public static List<String[]> getLinkedTableMappings() {
        List<String[]> mappings = new ArrayList<>();
        String raw = get("db.linked.tables", "");
        if (raw.isBlank()) {
            return mappings;
        }
        for (String entry : raw.split(",")) {
            String[] parts = entry.trim().split(":");
            if (parts.length == 2) {
                mappings.add(new String[]{parts[0].trim(), parts[1].trim()});
            }
        }
        return mappings;
    }
}
