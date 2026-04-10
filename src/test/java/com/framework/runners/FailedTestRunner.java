package com.framework.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

/**
 * FailedTestRunner — Re-runs only the scenarios that failed in the last run.
 *
 * How it works:
 *  1. TestRunner writes failed scenario URIs to target/rerun/rerun.txt
 *  2. This runner reads that file as its feature source
 *  3. Only those specific failing scenarios are re-executed
 *
 * Usage:
 *   mvn test -Dsurefire.suiteXmlFiles=testng-rerun.xml
 *
 * CI/CD Integration:
 *   Step 1: Run TestRunner (allow failure)
 *   Step 2: Run FailedTestRunner (fail the pipeline on any remaining failures)
 */
@CucumberOptions(
    features = "@target/rerun/rerun.txt",
    glue     = {
        "com.framework.hooks",
        "com.framework.steps"
    },
    plugin   = {
        "pretty",
        "html:reports/cucumber-reports/rerun-report.html",
        "json:reports/cucumber-reports/rerun-cucumber.json",
        "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
    },
    monochrome = true
)
public class FailedTestRunner extends AbstractTestNGCucumberTests {

    @Override
    @DataProvider(parallel = false) // Sequential for rerun (easier debugging)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
