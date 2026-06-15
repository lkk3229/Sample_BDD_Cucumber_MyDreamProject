package com.dreamportal.bdd.core;

import java.time.Duration;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import io.github.bonigarcia.wdm.WebDriverManager;

public final class DriverManager {

    private static final Logger log = LogManager.getLogger(DriverManager.class);
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() {
    }

    public static WebDriver createDriver() {
        String browser = ConfigManager.browser();
        boolean headless = ConfigManager.headless();

        WebDriver driver;
        switch (browser) {
            case "firefox":
                setup("firefox");
                driver = createFirefox(headless);
                break;
            case "edge":
                setup("edge");
                driver = createEdge(headless);
                break;
            case "chrome":
            default:
                setup("chrome");
                driver = createChrome(headless);
                break;
        }

        if (!headless && ConfigManager.maximize()) {
            driver.manage().window().maximize();
        }
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(ConfigManager.implicitWaitSeconds()));

        DRIVER.set(driver);
        log.info("Driver created: browser={}, headless={}", browser, headless);
        return driver;
    }

    public static WebDriver getDriver() {
        return DRIVER.get();
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            try {
                driver.quit();
            } catch (RuntimeException e) {
                log.warn("Error while quitting browser: {}", e.getMessage());
            } finally {
                DRIVER.remove();
            }
        }
    }

    private static WebDriver createChrome(boolean headless) {
        ChromeOptions options = new ChromeOptions();
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1920,1080", "--disable-gpu", "--no-sandbox", "--disable-dev-shm-usage");
        return new ChromeDriver(options);
    }

    private static WebDriver createEdge(boolean headless) {
        EdgeOptions options = new EdgeOptions();
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1920,1080", "--disable-gpu", "--no-sandbox");
        return new EdgeDriver(options);
    }

    private static WebDriver createFirefox(boolean headless) {
        FirefoxOptions options = new FirefoxOptions();
        if (headless) {
            options.addArguments("-headless");
        }
        options.addArguments("--width=1920", "--height=1080");
        return new FirefoxDriver(options);
    }

    private static void setup(String browser) {
        try {
            switch (browser) {
                case "firefox":
                    WebDriverManager.firefoxdriver().setup();
                    break;
                case "edge":
                    WebDriverManager.edgedriver().setup();
                    break;
                case "chrome":
                default:
                    WebDriverManager.chromedriver().setup();
                    break;
            }
        } catch (Exception e) {
            log.warn("Could not pre-download {} driver. Selenium Manager will handle it. {}", browser, e.getMessage());
        }
    }
}
