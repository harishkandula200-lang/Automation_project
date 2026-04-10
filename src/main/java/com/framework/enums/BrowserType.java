package com.framework.enums;

/**
 * Enum representing supported browser types.
 * Used by DriverFactory to switch browser instantiation cleanly.
 */
public enum BrowserType {

    CHROME("chrome"),
    FIREFOX("firefox"),
    EDGE("edge"),
    SAFARI("safari");

    private final String browserName;

    BrowserType(String browserName) {
        this.browserName = browserName;
    }

    public String getBrowserName() {
        return browserName;
    }

    /**
     * Factory method — converts a string (e.g. from config/CLI) to enum.
     * Case-insensitive matching.
     *
     * @param name browser name string
     * @return matching BrowserType
     * @throws IllegalArgumentException if browser is not supported
     */
    public static BrowserType fromString(String name) {
        for (BrowserType type : values()) {
            if (type.browserName.equalsIgnoreCase(name.trim())) {
                return type;
            }
        }
        throw new IllegalArgumentException(
            "Unsupported browser: '" + name + "'. Supported: chrome, firefox, edge, safari"
        );
    }
}
