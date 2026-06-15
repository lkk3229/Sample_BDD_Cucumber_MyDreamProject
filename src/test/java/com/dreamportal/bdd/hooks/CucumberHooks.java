package com.dreamportal.bdd.hooks;

import java.util.Collection;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.dreamportal.bdd.core.ContextStore;
import com.dreamportal.bdd.core.DriverManager;
import com.dreamportal.bdd.reports.ExtentManager;
import com.dreamportal.bdd.utils.ScreenshotUtil;

import io.cucumber.java.After;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

public class CucumberHooks {

    private static final Logger log = LogManager.getLogger(CucumberHooks.class);

    @Before
    public void startExtentScenario(Scenario scenario) {
        ExtentTest test = ExtentManager.createScenario(scenario.getName());
        Collection<String> tags = scenario.getSourceTagNames();
        if (!tags.isEmpty()) {
            test.assignCategory(tags.toArray(new String[0]));
        }
        test.info("Scenario started");
    }

    @Before("@ui")
    public void setUpUiScenario(Scenario scenario) {
        DriverManager.createDriver();
        log.info("Starting UI scenario: {}", scenario.getName());
    }

    @After("@ui")
    public void tearDownUiScenario(Scenario scenario) {
        ExtentTest test = ExtentManager.getScenario();
        WebDriver driver = DriverManager.getDriver();
        if (driver != null) {
            byte[] png = ScreenshotUtil.captureBytes(driver);
            if (png.length > 0) {
                scenario.attach(png, "image/png", "final-state");
                ScreenshotUtil.save(png, (scenario.isFailed() ? "FAIL_" : "PASS_") + scenario.getName());
                if (test != null) {
                    String base64 = java.util.Base64.getEncoder().encodeToString(png);
                    try {
                        test.info("Final state screenshot",
                                MediaEntityBuilder.createScreenCaptureFromBase64String(base64).build());
                    } catch (Exception ignored) {
                        test.warning("Could not embed screenshot in Extent report");
                    }
                }
            }
        }
        DriverManager.quitDriver();
        ContextStore.clear();
        log.info("Completed UI scenario: {}", scenario.getName());
    }

    @Before("not @ui")
    public void setUpApiLikeScenario() {
        ContextStore.clear();
    }

    @After("not @ui")
    public void tearDownApiLikeScenario() {
        ContextStore.clear();
    }

    @After
    public void closeExtentScenario(Scenario scenario) {
        ExtentTest test = ExtentManager.getScenario();
        if (test != null) {
            if (scenario.isFailed()) {
                test.log(Status.FAIL, "Scenario failed: " + scenario.getName());
            } else {
                test.log(Status.PASS, "Scenario passed: " + scenario.getName());
            }
        }
        ExtentManager.unloadScenario();
    }

    @AfterAll
    public static void flushExtentReport() {
        ExtentManager.flush();
        log.info("Extent report flushed: {}", ExtentManager.reportPath());
    }
}