package com.dreamportal.bdd.steps;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.SkipException;

import com.dreamportal.bdd.ai.ClassificationResult;
import com.dreamportal.bdd.ai.DreamCategory;
import com.dreamportal.bdd.ai.DreamClassifier;
import com.dreamportal.bdd.core.ConfigManager;
import com.dreamportal.bdd.core.ContextStore;
import com.dreamportal.bdd.core.DriverManager;
import com.dreamportal.bdd.model.DreamEntry;
import com.dreamportal.bdd.pages.DreamsDiaryPage;
import com.dreamportal.bdd.pages.DreamsTotalPage;
import com.dreamportal.bdd.pages.HomePage;
import com.dreamportal.bdd.utils.ExcelUtility;
import com.dreamportal.bdd.utils.TestDataGenerator;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class DreamPortalSteps {

    private static final String KEY_LAST_CLASSIFICATION = "lastClassification";
    private static final String KEY_AI_MISMATCHES = "aiMismatches";
    private static final String KEY_EXCEL_MISMATCHES = "excelMismatches";

    private final DreamClassifier classifier = new DreamClassifier();

    private WebDriver driver() {
        WebDriver driver = DriverManager.getDriver();
        if (driver == null) {
            throw new IllegalStateException("No active WebDriver. Use @ui tag for browser scenarios.");
        }
        return driver;
    }

    @Given("the user opens the Dream Portal home page")
    public void openHomePage() {
        new HomePage(driver()).openHome();
    }

    @Then("the loading animation is displayed initially")
    public void verifyLoadingAnimationVisible() {
        HomePage home = new HomePage(driver());
        Assert.assertTrue(home.isLoadingAnimationDisplayed(), "Loading animation should appear immediately");
    }

    @When("the user waits for the loading animation to disappear")
    public void waitForLoadingToDisappear() {
        HomePage home = new HomePage(driver());
        long elapsed = home.waitForLoadingToDisappear();
        ContextStore.scenario().put("loadingElapsedMs", elapsed);
    }

    @Then("the main content and My Dreams button are visible")
    public void verifyMainContentAndButton() {
        HomePage home = new HomePage(driver());
        Assert.assertTrue(home.isMainContentVisible(), "Main content should be visible");
        Assert.assertTrue(home.isDreamButtonVisible(), "My Dreams button should be visible");
        Assert.assertTrue(home.isDreamButtonEnabled(), "My Dreams button should be enabled");
        Assert.assertTrue("My Dreams".equalsIgnoreCase(home.getDreamButtonText()), "My Dreams button text mismatch");
    }

    @Then("the home page stats include {int} dreams and {int} days")
    public void verifyHomeStats(int dreams, int days) {
        HomePage home = new HomePage(driver());
        List<String> stats = home.getStatNumbers();
        Assert.assertTrue(stats.contains(String.valueOf(dreams)), "Dream count stat mismatch");
        Assert.assertTrue(stats.contains(String.valueOf(days)), "Day count stat mismatch");
    }

    @When("the user clicks the My Dreams button")
    public void clickMyDreamsButton() {
        HomePage home = new HomePage(driver());
        ContextStore.scenario().put("originalHandle", driver().getWindowHandle());
        home.clickMyDreams();
    }

    @Then("two new tabs open for diary and total pages")
    public void verifyTabsOpened() {
        WebDriver driver = driver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigManager.explicitWaitSeconds()));
        wait.until(ExpectedConditions.numberOfWindowsToBe(3));

        String original = ContextStore.scenario().get("originalHandle");
        List<String> openedUrls = new ArrayList<>();
        for (String handle : driver.getWindowHandles()) {
            if (handle.equals(original)) {
                continue;
            }
            driver.switchTo().window(handle);
            wait.until(d -> !"about:blank".equals(d.getCurrentUrl()));
            openedUrls.add(driver.getCurrentUrl());
        }

        boolean diaryOpened = openedUrls.stream().anyMatch(url -> url.contains("dreams-diary.html"));
        boolean totalOpened = openedUrls.stream().anyMatch(url -> url.contains("dreams-total.html"));

        Assert.assertTrue(diaryOpened, "Diary tab not found. Opened URLs: " + openedUrls);
        Assert.assertTrue(totalOpened, "Total tab not found. Opened URLs: " + openedUrls);
        driver.switchTo().window(original);
    }

    @Given("the user opens the Dreams Diary page")
    public void openDreamsDiaryPage() {
        new DreamsDiaryPage(driver()).openDiary();
    }

    @Then("the diary contains exactly {int} entries")
    public void verifyDiaryRowCount(int expectedCount) {
        DreamsDiaryPage diary = new DreamsDiaryPage(driver());
        Assert.assertEquals(diary.getRowCount(), expectedCount, "Diary row count mismatch");
    }

    @Then("all dream types are either Good or Bad")
    public void verifyDreamTypes() {
        DreamsDiaryPage diary = new DreamsDiaryPage(driver());
        for (DreamEntry entry : diary.getDreamEntries()) {
            Assert.assertTrue(entry.hasValidType(), "Invalid type for entry: " + entry);
        }
    }

    @Then("each diary row is complete")
    public void verifyRowsComplete() {
        DreamsDiaryPage diary = new DreamsDiaryPage(driver());
        List<DreamEntry> entries = diary.getDreamEntries();
        Assert.assertFalse(entries.isEmpty(), "Diary should not be empty");
        for (DreamEntry entry : entries) {
            Assert.assertTrue(entry.isComplete(), "Incomplete row: " + entry);
        }
    }

    @Then("recurring dreams include {string} and {string}")
    public void verifyRecurringDreamNames(String expected1, String expected2) {
        DreamsDiaryPage diary = new DreamsDiaryPage(driver());
        Set<String> recurring = diary.getRecurringDreamNames();
        Assert.assertTrue(recurring.contains(expected1), "Recurring dream missing: " + expected1);
        Assert.assertTrue(recurring.contains(expected2), "Recurring dream missing: " + expected2);
    }

    @Given("the user opens the Dreams Total page")
    public void openDreamsTotalPage() {
        new DreamsTotalPage(driver()).openTotal();
    }

    @Then("summary metrics are Good={int} Bad={int} Total={int} Recurring={int}")
    public void verifySummaryMetrics(int good, int bad, int total, int recurring) {
        DreamsTotalPage totalPage = new DreamsTotalPage(driver());
        Assert.assertEquals(totalPage.getGoodDreams(), good, "Good dream count mismatch");
        Assert.assertEquals(totalPage.getBadDreams(), bad, "Bad dream count mismatch");
        Assert.assertEquals(totalPage.getTotalDreams(), total, "Total dream count mismatch");
        Assert.assertEquals(totalPage.getRecurringDreams(), recurring, "Recurring dream count mismatch");
    }

    @Then("good and bad dream totals add up to total dreams")
    public void verifySummarySanity() {
        DreamsTotalPage totalPage = new DreamsTotalPage(driver());
        Assert.assertEquals(totalPage.getGoodDreams() + totalPage.getBadDreams(), totalPage.getTotalDreams(),
                "Good + Bad should equal Total");
    }

    @Then("the recurring total matches diary-derived recurring dreams")
    public void verifyRecurringConsistency() {
        DreamsDiaryPage diary = new DreamsDiaryPage(driver()).openDiary();
        int recurringFromDiary = diary.getRecurringDreamNames().size();
        DreamsTotalPage totalPage = new DreamsTotalPage(driver()).openTotal();
        Assert.assertEquals(totalPage.getRecurringDreams(), recurringFromDiary,
                "Recurring total should match diary-derived recurring count");
    }

    @Given("AI validation is enabled")
    public void ensureAiEnabled() {
        if (!ConfigManager.aiEnabled()) {
            throw new SkipException("AI validation disabled via ai.enabled=false");
        }
    }

    @When("AI classifies the dream {string}")
    public void classifySingleDream(String dreamName) {
        ContextStore.scenario().put(KEY_LAST_CLASSIFICATION, classifier.classifyDetailed(dreamName));
    }

    @Then("the AI result is {string}")
    public void verifySingleClassification(String expectedCategory) {
        ClassificationResult result = ContextStore.scenario().get(KEY_LAST_CLASSIFICATION);
        DreamCategory expected = DreamCategory.valueOf(expectedCategory.toUpperCase());
        Assert.assertEquals(result.getCategory(), expected,
                "AI classification mismatch. Expected " + expected + " but got " + result);
    }

    @When("AI validates all unique diary dreams against table categories")
    public void validateAiAgainstDiary() {
        DreamsDiaryPage diary = new DreamsDiaryPage(driver()).openDiary();
        Map<String, String> expectedByName = new LinkedHashMap<>();
        for (DreamEntry entry : diary.getDreamEntries()) {
            expectedByName.putIfAbsent(entry.getName(), entry.getType());
        }

        List<String> mismatches = new ArrayList<>();
        expectedByName.forEach((dreamName, typeFromUi) -> {
            ClassificationResult result = classifier.classifyDetailed(dreamName);
            DreamCategory expected = DreamCategory.fromText(typeFromUi);
            if (result.getCategory() != expected) {
                mismatches.add(dreamName + " expected=" + expected + " actual=" + result);
            }
        });

        ContextStore.scenario().put(KEY_AI_MISMATCHES, mismatches);
    }

    @Then("all AI diary validations pass")
    public void verifyAiDiaryValidationPasses() {
        List<String> mismatches = ContextStore.scenario().get(KEY_AI_MISMATCHES);
        Assert.assertTrue(mismatches == null || mismatches.isEmpty(), "AI diary mismatches: " + mismatches);
    }

    @When("AI validates all dreams from Excel seed data")
    public void validateAiAgainstExcel() throws Exception {
        String filePath = TestDataGenerator.ensureDefault();
        ExcelUtility xl = new ExcelUtility(filePath);
        int lastRow = xl.getRowCount(TestDataGenerator.SHEET);

        List<String> mismatches = new ArrayList<>();
        for (int row = 1; row <= lastRow; row++) {
            String dreamName = xl.getCellData(TestDataGenerator.SHEET, row, 0);
            String expectedType = xl.getCellData(TestDataGenerator.SHEET, row, 1);
            ClassificationResult result = classifier.classifyDetailed(dreamName);
            DreamCategory expected = DreamCategory.fromText(expectedType);
            if (result.getCategory() != expected) {
                mismatches.add("row=" + row + " dream='" + dreamName + "' expected=" + expected + " actual=" + result);
            }
        }

        ContextStore.scenario().put(KEY_EXCEL_MISMATCHES, mismatches);
    }

    @Then("all Excel AI validations pass")
    public void verifyAiExcelValidationPasses() {
        List<String> mismatches = ContextStore.scenario().get(KEY_EXCEL_MISMATCHES);
        Assert.assertTrue(mismatches == null || mismatches.isEmpty(), "AI Excel mismatches: " + mismatches);
    }
}
