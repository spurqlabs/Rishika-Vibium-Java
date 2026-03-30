package pages;

import utils.ConfigReader;
import utils.ReportUtils;
import utils.VibiumDriver;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * BasePage provides common browser operations used by all page objects.
 * Every page class should extend this.
 */
public abstract class BasePage {

    protected final VibiumDriver driver;

    public BasePage(VibiumDriver driver) {
        this.driver = driver;
    }

    // ── Navigation ────────────────────────────────────────────────────────────

    public void navigateTo(String url) {
        driver.navigate(url);
        driver.waitForLoad();
    }

    // ── Generic Interactions ──────────────────────────────────────────────────

    protected void fill(String selector, String value) {
        driver.waitForElement(selector);
        driver.fill(selector, value);
    }

    protected void click(String selector) {
        driver.waitForElement(selector);
        driver.click(selector);
    }

    protected String getText(String selector) {
        driver.waitForElement(selector);
        return driver.getText(selector);
    }

    protected boolean isVisible(String selector) {
        return driver.isVisible(selector);
    }

    protected boolean isEnabled(String selector) {
        return driver.isEnabled(selector);
    }

    // ── Waiting ───────────────────────────────────────────────────────────────

    protected void waitForElement(String selector) {
        driver.waitForElement(selector);
    }

    protected void waitForElement(String selector, int timeoutMs) {
        driver.waitForElement(selector, timeoutMs);
    }

    protected void waitForUrl(String urlFragment) {
        driver.waitForUrl(urlFragment);
    }

    protected void type(String selector, String value) {
        driver.type(selector, value);
    }

    protected void evaluate(String expression) {
        driver.evaluate(expression);
    }

    // ── Screenshots ───────────────────────────────────────────────────────────

    public String takeScreenshot(String name) {
        String screenshotsDir = ConfigReader.get("screenshotsDir");
        new File(screenshotsDir).mkdirs();

        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String filePath = screenshotsDir + "/" + name + "_" + timestamp + ".png";

        driver.screenshot(filePath);
        ReportUtils.attachScreenshot(filePath);
        return filePath;
    }

    // ── Page Identity ─────────────────────────────────────────────────────────

    public String getTitle() {
        return driver.getPageTitle();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
}
