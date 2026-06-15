package com.dreamportal.bdd.reports;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IExecutionListener;

public class ExtentExecutionListener implements IExecutionListener {

    private static final Logger log = LogManager.getLogger(ExtentExecutionListener.class);

    @Override
    public void onExecutionStart() {
        ExtentManager.getInstance();
        log.info("Extent execution listener initialized");
    }

    @Override
    public void onExecutionFinish() {
        ExtentManager.flush();
        log.info("Extent report flushed from TestNG execution listener: {}", ExtentManager.reportPath());
    }
}
