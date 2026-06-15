package com.dreamportal.bdd.pages;

import java.util.List;
import java.util.NoSuchElementException;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import com.dreamportal.bdd.core.ConfigManager;

public class DreamsTotalPage extends BasePage {

    private static final By TABLE = By.id("dreamsTotal");
    private static final By ROWS = By.cssSelector("#dreamsTotal tbody tr");
    private static final By CELLS = By.tagName("td");

    public DreamsTotalPage(WebDriver driver) {
        super(driver);
    }

    public DreamsTotalPage openTotal() {
        open(ConfigManager.totalUrl());
        wait.until(ExpectedConditions.visibilityOfElementLocated(TABLE));
        return this;
    }

    public int getCountFor(String label) {
        for (WebElement row : findAll(ROWS)) {
            List<WebElement> cells = row.findElements(CELLS);
            if (cells.size() >= 2 && cells.get(0).getText().trim().equalsIgnoreCase(label)) {
                return Integer.parseInt(cells.get(1).getText().trim());
            }
        }
        throw new NoSuchElementException("Summary label not found: " + label);
    }

    public int getGoodDreams() {
        return getCountFor("Good Dreams");
    }

    public int getBadDreams() {
        return getCountFor("Bad Dreams");
    }

    public int getTotalDreams() {
        return getCountFor("Total Dreams");
    }

    public int getRecurringDreams() {
        return getCountFor("Recurring Dreams");
    }
}
