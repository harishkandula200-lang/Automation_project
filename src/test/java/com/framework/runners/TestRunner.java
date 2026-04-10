package com.framework.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

/**
 * TestRunner — Main Cucumber Test Runner (TestNG-based)
 *
 * CucumberOptions breakdown:
 *  features   → where .feature files live
 *  glue       → packages containing Step Defs + Hooks (Cucumber scans these)
 *  plugin     → report generators:
 *                 pretty       → readable console output
 *                 html         → built-in Cucumber HTML report
 *                 json         → for CI/CD pipeline consumption
 *                 rerun        → writes failed scenarios to rerun.txt
 *                 extent       → ExtentReports rich HTML (via adapter)
 *  tags       → filter by tags — override via CLI: -Dcucumber.filter.tags="@Smoke"
 *  monochrome → cleaner console output (no ANSI escape sequences)
 *  dryRun     → validates step definitions exist without executing tests
 *
 * Usage:
 *  Run all: mvn test
 *  Smoke only: mvn test -Dcucumber.filter.tags="@Smoke"
 *  Headless Chrome: mvn test -Pheadless
 *  Firefox: mvn test -Pfirefox
 */
@CucumberOptions(
    features   = "src/test/resources/features",
    glue       = {
        "com.framework.hooks",
        "com.framework.steps"
    },
    plugin     = {
        "pretty",
        "html:reports/cucumber-reports/cucumber.html",
        "json:reports/cucumber-reports/cucumber.json",
        "junit:reports/cucumber-reports/cucumber.xml",
        "rerun:target/rerun/rerun.txt",
        "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
    },
    tags       = "not @Ignore",
    monochrome = true,
    dryRun     = false,
    publish    = false
)
public class TestRunner extends AbstractTestNGCucumberTests {

    /**
     * Controls parallel execution at scenario level.
     * parallel=true → each scenario runs in its own thread.
     * Thread count controlled in testng.xml (data-provider-thread-count).
     *
     * IMPORTANT: parallel=true requires ThreadLocal WebDriver (DriverManager).
     * The framework already handles this correctly.
     */
    @Override
    @DataProvider(parallel = true)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
