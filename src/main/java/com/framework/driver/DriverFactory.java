package com.framework.driver;

import com.framework.config.ConfigManager;
import com.framework.enums.BrowserType;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.firefox.FirefoxProfile;
import org.openqa.selenium.safari.SafariDriver;

import java.time.Duration;

/**
 * DriverFactory — Creates and configures WebDriver instances.
 *
 * Responsibilities:
 *  - Resolves browser type from config/CLI
 *  - Sets browser options (headless, incognito, performance flags)
 *  - Uses WebDriverManager to auto-manage driver binaries
 *  - Applies timeouts and registers the driver in DriverManager (ThreadLocal)
 *
 * Call:  DriverFactory.initDriver()  →  DriverManager.getDriver()
 */
public final class DriverFactory {

    private static final Logger log = LogManager.getLogger(DriverFactory.class);
    private static final ConfigManager config = ConfigManager.getInstance();

    private DriverFactory() {}

    /**
     * Main entry point. Creates a WebDriver based on config and stores it in DriverManager.
     */
    public static void initDriver() {
        String browserName = config.getBrowser();
        boolean headless   = config.isHeadless();

        log.info("Initializing browser: '{}' | Headless: {}", browserName, headless);

        BrowserType browserType = BrowserType.fromString(browserName);
        WebDriver driver;

        switch (browserType) {
            case CHROME   -> driver = initChrome(headless);
            case FIREFOX  -> driver = initFirefox(headless);
            case EDGE     -> driver = initEdge(headless);
            case SAFARI   -> driver = initSafari();
            default       -> throw new IllegalArgumentException("Unsupported browser: " + browserName);
        }

        applyTimeouts(driver);
        if (config.getBoolean("browser.maximize", true)) {
            driver.manage().window().maximize();
        }

        DriverManager.setDriver(driver);
        log.info("WebDriver initialized successfully for thread: {}", Thread.currentThread().getName());
    }

    // ── Chrome ────────────────────────────────────────────────────────────────
    private static WebDriver initChrome(boolean headless) {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();

        // Performance & stability flags
        options.addArguments(
            "--disable-notifications",
            "--disable-popup-blocking",
            "--disable-infobars",
            "--disable-extensions",
            "--no-sandbox",                  // Required in Docker/CI
            "--disable-dev-shm-usage",       // Required in Docker (shared memory)
            "--disable-gpu",                 // Required in headless mode
            "--window-size=1920,1080",
            "--remote-allow-origins=*"
        );

        if (headless) {
            options.addArguments("--headless=new"); // Chrome 112+ headless mode
            log.debug("Chrome running in headless mode");
        }

        // Disable "Chrome is being controlled by automated software" bar
        options.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
        options.setExperimentalOption("useAutomationExtension", false);

        // Page load strategy: NORMAL waits for full load; EAGER waits for DOMContentLoaded
        options.setPageLoadStrategy(PageLoadStrategy.NORMAL);

        return new ChromeDriver(options);
    }

    // ── Firefox ───────────────────────────────────────────────────────────────
    private static WebDriver initFirefox(boolean headless) {
        WebDriverManager.firefoxdriver().setup();
        FirefoxOptions options = new FirefoxOptions();
        FirefoxProfile profile = new FirefoxProfile();

        // Disable update notifications
        profile.setPreference("app.update.enabled", false);
        profile.setPreference("dom.webnotifications.enabled", false);

        options.setProfile(profile);
        options.addArguments("--width=1920", "--height=1080");

        if (headless) {
            options.addArguments("--headless");
            log.debug("Firefox running in headless mode");
        }

        return new FirefoxDriver(options);
    }

    // ── Edge ──────────────────────────────────────────────────────────────────
    private static WebDriver initEdge(boolean headless) {
        WebDriverManager.edgedriver().setup();
        EdgeOptions options = new EdgeOptions();
        options.addArguments(
            "--disable-notifications",
            "--no-sandbox",
            "--disable-dev-shm-usage",
            "--window-size=1920,1080"
        );

        if (headless) {
            options.addArguments("--headless=new");
            log.debug("Edge running in headless mode");
        }

        return new EdgeDriver(options);
    }

    // ── Safari (macOS only, no headless support) ──────────────────────────────
    private static WebDriver initSafari() {
        log.warn("Safari does not support headless mode. Running in normal mode.");
        return new SafariDriver();
    }

    // ── Apply global timeouts ─────────────────────────────────────────────────
    private static void applyTimeouts(WebDriver driver) {
        driver.manage().timeouts()
            .pageLoadTimeout(Duration.ofSeconds(config.getPageLoadTimeout()))
            .scriptTimeout(Duration.ofSeconds(config.getInt("script.timeout", 10)));
        // NOTE: implicit wait intentionally set to 0 — we use explicit waits only
        // Mixing implicit + explicit waits causes unpredictable behavior
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));
        log.debug("Timeouts applied — pageLoad: {}s, script: {}s",
            config.getPageLoadTimeout(), config.getInt("script.timeout", 10));
    }
}
