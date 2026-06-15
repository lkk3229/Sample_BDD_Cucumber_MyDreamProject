package com.dreamportal.bdd.pages;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import com.dreamportal.bdd.core.ConfigManager;
import com.dreamportal.bdd.model.DreamEntry;

public class DreamsDiaryPage extends BasePage {

    private static final By TABLE = By.id("dreamsDiary");
    private static final By ROWS = By.cssSelector("#dreamsDiary tbody tr");
    private static final By CELLS = By.tagName("td");

    public DreamsDiaryPage(WebDriver driver) {
        super(driver);
    }

    public DreamsDiaryPage openDiary() {
        open(ConfigManager.diaryUrl());
        wait.until(ExpectedConditions.visibilityOfElementLocated(TABLE));
        return this;
    }

    public List<DreamEntry> getDreamEntries() {
        List<DreamEntry> entries = new ArrayList<>();
        for (WebElement row : findAll(ROWS)) {
            List<WebElement> cells = row.findElements(CELLS);
            String name = cells.size() > 0 ? cells.get(0).getText() : "";
            String daysAgo = cells.size() > 1 ? cells.get(1).getText() : "";
            String type = cells.size() > 2 ? cells.get(2).getText() : "";
            entries.add(new DreamEntry(name, daysAgo, type));
        }
        return entries;
    }

    public int getRowCount() {
        return findAll(ROWS).size();
    }

    public List<String> getDreamNames() {
        return getDreamEntries().stream().map(DreamEntry::getName).collect(Collectors.toList());
    }

    public Set<String> getRecurringDreamNames() {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (String name : getDreamNames()) {
            counts.merge(name, 1, Integer::sum);
        }
        Set<String> recurring = new LinkedHashSet<>();
        counts.forEach((name, count) -> {
            if (count > 1) {
                recurring.add(name);
            }
        });
        return recurring;
    }
}
