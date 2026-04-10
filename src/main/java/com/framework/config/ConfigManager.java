package com.framework.config;

import com.framework.constants.FrameworkConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * ConfigManager — Thread-safe Singleton Configuration Manager
 *
 * Load order (later overrides earlier):
 *   1. Base config.properties
 *   2. Environment-specific properties (e.g. staging.properties)
 *   3. System properties / JVM args (-Dkey=value)
 *
 * Usage:
 *   ConfigManager.getInstance().get("app.url")
 *   ConfigManager.getInstance().getInt("explicit.wait")
 *   ConfigManager.getInstance().getBoolean("headless")
 */
public class ConfigManager {

    private static final Logger log = LogManager.getLogger(ConfigManager.class);

    // Volatile ensures visibility across threads in double-checked locking
    private static volatile ConfigManager instance;
    private final Properties properties;

    // ── Constructor: loads and merges all property sources ────────────────────
    private ConfigManager() {
        properties = new Properties();
        loadBaseConfig();
        loadEnvironmentOverrides();
        applySystemPropertyOverrides();
        log.info("ConfigManager initialized. Environment: '{}'", get("app.env"));
    }

    // ── Thread-safe Double-Checked Locking Singleton ──────────────────────────
    public static ConfigManager getInstance() {
        if (instance == null) {
            synchronized (ConfigManager.class) {
                if (instance == null) {
                    instance = new ConfigManager();
                }
            }
        }
        return instance;
    }

    // ── Load base config.properties ───────────────────────────────────────────
    private void loadBaseConfig() {
        try (InputStream stream = new FileInputStream(FrameworkConstants.CONFIG_PROPERTIES_PATH)) {
            properties.load(stream);
            log.debug("Base config loaded from: {}", FrameworkConstants.CONFIG_PROPERTIES_PATH);
        } catch (IOException e) {
            throw new RuntimeException(
                "FATAL: Cannot load base config from: " + FrameworkConstants.CONFIG_PROPERTIES_PATH, e
            );
        }
    }

    // ── Load environment-specific overrides (e.g. staging.properties) ─────────
    private void loadEnvironmentOverrides() {
        // Priority: System property > JVM arg > base config value
        String env = System.getProperty("env", properties.getProperty("app.env", FrameworkConstants.DEFAULT_ENV));

        if (!"dev".equalsIgnoreCase(env)) {
            String envConfigPath = FrameworkConstants.CONFIG_DIR + env + ".properties";
            try (InputStream stream = new FileInputStream(envConfigPath)) {
                properties.load(stream);
                log.info("Environment override loaded: {}", envConfigPath);
            } catch (IOException e) {
                log.warn("No environment config found for '{}', using base config only. Path: {}",
                    env, envConfigPath);
            }
        }
    }

    // ── Override with any -Dkey=value JVM args passed from CLI/CI ────────────
    private void applySystemPropertyOverrides() {
        String[] overridableKeys = {
            "browser", "headless", "env", "app.url",
            "explicit.wait", "page.load.timeout"
        };
        for (String key : overridableKeys) {
            String sysValue = System.getProperty(key);
            if (sysValue != null && !sysValue.isBlank()) {
                properties.setProperty(key, sysValue);
                log.debug("System property override applied: {}={}", key, sysValue);
            }
        }
    }

    // ── Public Getters ────────────────────────────────────────────────────────

    /**
     * Get a property value as String.
     * @throws RuntimeException if key not found (fail fast over silent nulls)
     */
    public String get(String key) {
        String value = properties.getProperty(key);
        if (value == null) {
            throw new RuntimeException(
                "Missing config key: '" + key + "'. Add it to config.properties."
            );
        }
        return value.trim();
    }

    /**
     * Get with a default fallback (does NOT throw if key missing).
     */
    public String get(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue).trim();
    }

    /** Get property as int */
    public int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    /** Get property as int with default */
    public int getInt(String key, int defaultValue) {
        try {
            return getInt(key);
        } catch (RuntimeException e) {
            return defaultValue;
        }
    }

    /** Get property as boolean */
    public boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }

    /** Get property as boolean with default */
    public boolean getBoolean(String key, boolean defaultValue) {
        try {
            return getBoolean(key);
        } catch (RuntimeException e) {
            return defaultValue;
        }
    }

    // ── Convenience shortcuts (commonly accessed config values) ───────────────

    public String getAppUrl()        { return get("app.url"); }
    public String getBrowser()       { return get("browser", FrameworkConstants.DEFAULT_BROWSER); }
    public boolean isHeadless()      { return getBoolean("headless", false); }
    public int getExplicitWait()     { return getInt("explicit.wait", FrameworkConstants.DEFAULT_EXPLICIT_WAIT); }
    public int getPageLoadTimeout()  { return getInt("page.load.timeout", FrameworkConstants.DEFAULT_PAGE_LOAD_TIMEOUT); }
    public boolean screenshotOnFailure() { return getBoolean("screenshot.on.failure", true); }
    public String getExcelPath()     { return get("excel.path", FrameworkConstants.EXCEL_FILE_PATH); }
}
