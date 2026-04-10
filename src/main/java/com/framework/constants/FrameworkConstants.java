package com.framework.constants;

import java.io.File;

/**
 * FrameworkConstants
 *
 * Centralizes all hard-coded string constants, file paths, and timeout values.
 * Prevents magic numbers / strings scattered across the codebase.
 */
public final class FrameworkConstants {

    // Private constructor — utility class, not to be instantiated
    private FrameworkConstants() {
        throw new UnsupportedOperationException("FrameworkConstants is a utility class.");
    }

    // ── Config Paths ──────────────────────────────────────────────────────────
    public static final String CONFIG_PROPERTIES_PATH =
        "src/test/resources/config/config.properties";
    public static final String CONFIG_DIR =
        "src/test/resources/config/";

    // ── Test Data ─────────────────────────────────────────────────────────────
    public static final String EXCEL_FILE_PATH =
        "src/test/resources/testdata/TestData.xlsx";

    // ── Reports & Screenshots ─────────────────────────────────────────────────
    public static final String SCREENSHOT_DIR =
        "reports" + File.separator + "screenshots" + File.separator;
    public static final String EXTENT_REPORT_DIR =
        "reports" + File.separator + "extent-reports" + File.separator;
    public static final String EXTENT_REPORT_NAME =
        "ExtentReport.html";

    // ── Excel Sheet Names ─────────────────────────────────────────────────────
    public static final String LOGIN_SHEET         = "LoginData";
    public static final String PRODUCT_SHEET       = "ProductData";
    public static final String CHECKOUT_SHEET      = "CheckoutData";
    public static final String CART_SHEET          = "CartData";

    // ── Wait Defaults (fallbacks if properties not loaded) ────────────────────
    public static final int DEFAULT_EXPLICIT_WAIT   = 15;
    public static final int DEFAULT_PAGE_LOAD_TIMEOUT = 30;
    public static final int DEFAULT_SCRIPT_TIMEOUT  = 10;
    public static final int DEFAULT_POLLING_MS      = 500;

    // ── Test Tags ─────────────────────────────────────────────────────────────
    public static final String TAG_SMOKE       = "@Smoke";
    public static final String TAG_REGRESSION  = "@Regression";
    public static final String TAG_SANITY      = "@Sanity";
    public static final String TAG_LOGIN       = "@Login";
    public static final String TAG_CART        = "@Cart";
    public static final String TAG_CHECKOUT    = "@Checkout";

    // ── Browser Defaults ──────────────────────────────────────────────────────
    public static final String DEFAULT_BROWSER  = "chrome";
    public static final String DEFAULT_ENV      = "dev";

    // ── URL Keys ──────────────────────────────────────────────────────────────
    public static final String APP_URL_KEY       = "app.url";
    public static final String BROWSER_KEY       = "browser";
    public static final String HEADLESS_KEY      = "headless";
    public static final String IMPLICIT_WAIT_KEY = "implicit.wait";
    public static final String EXPLICIT_WAIT_KEY = "explicit.wait";
    public static final String PAGE_LOAD_KEY     = "page.load.timeout";
    public static final String SCREENSHOT_KEY    = "screenshot.on.failure";
    public static final String EXCEL_PATH_KEY    = "excel.path";
}
