package com.dreamportal.bdd.core;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class ConfigManager {

    private static final Logger log = LogManager.getLogger(ConfigManager.class);
    private static final String CONFIG_FILE = "config.properties";
    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream in = ConfigManager.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (in == null) {
                throw new IllegalStateException(CONFIG_FILE + " not found on classpath");
            }
            PROPERTIES.load(in);
            log.info("Loaded test configuration from {}", CONFIG_FILE);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load " + CONFIG_FILE, e);
        }
    }

    private ConfigManager() {
    }

    public static String get(String key) {
        String systemValue = System.getProperty(key);
        if (systemValue != null && !systemValue.isBlank()) {
            return systemValue.trim();
        }
        String value = PROPERTIES.getProperty(key);
        return value == null ? null : value.trim();
    }

    public static String get(String key, String defaultValue) {
        String value = get(key);
        return value == null || value.isBlank() ? defaultValue : value;
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        String value = get(key);
        return value == null || value.isBlank() ? defaultValue : Boolean.parseBoolean(value);
    }

    public static int getInt(String key, int defaultValue) {
        String value = get(key);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            log.warn("Configuration {}={} is not a number. Using {}", key, value, defaultValue);
            return defaultValue;
        }
    }

    public static String baseUrl() {
        return get("base.url", "https://arjitnigam.github.io/myDreams/");
    }

    public static String diaryUrl() {
        return baseUrl() + get("diary.path", "dreams-diary.html");
    }

    public static String totalUrl() {
        return baseUrl() + get("total.path", "dreams-total.html");
    }

    public static String browser() {
        return get("browser", "chrome").toLowerCase();
    }

    public static boolean headless() {
        return getBoolean("headless", true);
    }

    public static boolean maximize() {
        return getBoolean("maximize", true);
    }

    public static int implicitWaitSeconds() {
        return getInt("implicit.wait.seconds", 0);
    }

    public static int explicitWaitSeconds() {
        return getInt("explicit.wait.seconds", 15);
    }

    public static int loadingTimeoutSeconds() {
        return getInt("loading.timeout.seconds", 10);
    }

    public static boolean aiEnabled() {
        return getBoolean("ai.enabled", true);
    }

    public static String aiProvider() {
        return get("ai.provider", "auto").toLowerCase();
    }

    public static String openAiUrl() {
        return get("openai.api.url", "https://api.openai.com/v1/chat/completions");
    }

    public static String openAiModel() {
        return get("openai.model", "gpt-4o-mini");
    }

    public static String openAiKey() {
        String env = System.getenv("OPENAI_API_KEY");
        if (env != null && !env.isBlank()) {
            return env.trim();
        }
        return get("openai.api.key", "");
    }
}
