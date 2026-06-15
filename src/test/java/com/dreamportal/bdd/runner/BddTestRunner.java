package com.dreamportal.bdd.runner;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Listeners;

import com.dreamportal.bdd.reports.ExtentExecutionListener;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@Listeners(ExtentExecutionListener.class)
@CucumberOptions(
        features = "src/test/resources/features",
        glue = { "com.dreamportal.bdd.steps", "com.dreamportal.bdd.hooks" },
        tags = "not @wip",
        plugin = {
                "pretty",
                "html:target/cucumber-reports/cucumber.html",
                "json:target/cucumber-reports/cucumber.json",
                "rerun:target/rerun.txt"
        },
        monochrome = true,
        publish = false)
public class BddTestRunner extends AbstractTestNGCucumberTests {

    @Override
    @DataProvider(parallel = true)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}