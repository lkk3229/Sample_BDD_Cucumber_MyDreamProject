package com.dreamportal.bdd.reports;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.dreamportal.bdd.core.ConfigManager;

public final class ExtentManager {

    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> CURRENT_TEST = new ThreadLocal<>();
    private static String reportPath;

    private ExtentManager() {
    }

    public static synchronized ExtentReports getInstance() {
        if (extent == null) {
            String dir = "reports";
            new File(dir).mkdirs();
            String ts = new SimpleDateFormat("yyyy.MM.dd.HH.mm.ss").format(new Date());
            reportPath = dir + File.separator + "ExtentReport_" + ts + ".html";

            ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
            spark.config().setDocumentTitle("Dream Portal BDD Report");
            spark.config().setReportName("Dream Portal - Cucumber BDD Execution");
            spark.config().setTheme(Theme.DARK);

            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Application", "Dream Portal");
            extent.setSystemInfo("Base URL", ConfigManager.baseUrl());
            extent.setSystemInfo("Browser", ConfigManager.browser());
            extent.setSystemInfo("Headless", String.valueOf(ConfigManager.headless()));
            extent.setSystemInfo("AI Provider", ConfigManager.aiProvider());
            extent.setSystemInfo("User", System.getProperty("user.name"));
            extent.setSystemInfo("OS", System.getProperty("os.name"));
            extent.setSystemInfo("Java", System.getProperty("java.version"));
        }
        return extent;
    }

    public static ExtentTest createScenario(String scenarioName) {
        ExtentTest test = getInstance().createTest(scenarioName);
        CURRENT_TEST.set(test);
        return test;
    }

    public static ExtentTest getScenario() {
        return CURRENT_TEST.get();
    }

    public static void unloadScenario() {
        CURRENT_TEST.remove();
    }

    public static synchronized void flush() {
        if (extent != null) {
            extent.flush();
        }
    }

    public static String reportPath() {
        return reportPath;
    }
}
