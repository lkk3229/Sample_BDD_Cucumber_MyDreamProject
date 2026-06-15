package com.dreamportal.bdd.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

public final class ScreenshotUtil {

    private static final Logger log = LogManager.getLogger(ScreenshotUtil.class);
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private ScreenshotUtil() {
    }

    public static byte[] captureBytes(WebDriver driver) {
        if (driver == null) {
            return new byte[0];
        }
        try {
            return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
        } catch (RuntimeException e) {
            log.warn("Screenshot capture failed: {}", e.getMessage());
            return new byte[0];
        }
    }

    public static String save(byte[] bytes, String scenarioName) {
        if (bytes == null || bytes.length == 0) {
            return null;
        }
        try {
            Path dir = Paths.get("screenshots");
            Files.createDirectories(dir);
            String safeName = scenarioName.replaceAll("[^a-zA-Z0-9-_]", "_");
            Path file = dir.resolve(safeName + "_" + LocalDateTime.now().format(TS) + ".png");
            Files.write(file, bytes);
            return file.toAbsolutePath().toString();
        } catch (IOException e) {
            log.warn("Unable to persist screenshot: {}", e.getMessage());
            return null;
        }
    }
}
