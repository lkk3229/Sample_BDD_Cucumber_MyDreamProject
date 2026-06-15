package com.dreamportal.bdd.pages;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.dreamportal.bdd.core.ConfigManager;

public class HomePage extends BasePage {

    private static final By LOADING_ANIMATION = By.id("loadingAnimation");
    private static final By MAIN_CONTENT = By.id("mainContent");
    private static final By DREAM_BUTTON = By.id("dreamButton");
    private static final By STAT_NUMBERS = By.cssSelector(".dream-stats .stat-number");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage openHome() {
        open(ConfigManager.baseUrl());
        return this;
    }

    public boolean isLoadingAnimationDisplayed() {
        return isDisplayed(LOADING_ANIMATION);
    }

    public long waitForLoadingToDisappear() {
        long start = System.currentTimeMillis();
        new WebDriverWait(driver, Duration.ofSeconds(ConfigManager.loadingTimeoutSeconds()))
                .until(ExpectedConditions.invisibilityOfElementLocated(LOADING_ANIMATION));
        return System.currentTimeMillis() - start;
    }

    public boolean isMainContentVisible() {
        try {
            waitForVisible(MAIN_CONTENT);
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }

    public boolean isDreamButtonVisible() {
        try {
            waitForVisible(DREAM_BUTTON);
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }

    public boolean isDreamButtonEnabled() {
        return waitForClickable(DREAM_BUTTON).isEnabled();
    }

    public String getDreamButtonText() {
        return getText(DREAM_BUTTON);
    }

    public List<String> getStatNumbers() {
        return findAll(STAT_NUMBERS).stream().map(WebElement::getText).map(String::trim).collect(Collectors.toList());
    }

    public void clickMyDreams() {
        safeClick(DREAM_BUTTON);
    }
}
