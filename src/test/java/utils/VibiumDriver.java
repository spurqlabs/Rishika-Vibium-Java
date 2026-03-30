package utils;

import com.vibium.Browser;
import com.vibium.Page;
import com.vibium.Vibium;
import com.vibium.types.FindOptions;
import com.vibium.types.StartOptions;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * VibiumDriver wraps the official Vibium Java SDK.
 *
 * Replaces the manual BiDi JSON pipe implementation — the SDK handles
 * all binary communication with vibium.exe internally.
 */
public class VibiumDriver {

    private static final Logger logger = LogManager.getLogger(VibiumDriver.class);

    private Browser browser;
    private Page    page;

    // ── Session lifecycle ─────────────────────────────────────────────────────

    public void startBrowser() {
        logger.info("Starting Vibium browser");
        boolean headless = ConfigReader.getBoolean("headless");
        browser = Vibium.start(new StartOptions().headless(headless));
        page    = browser.page();
        logger.info("Vibium browser started (headless={})", headless);
    }

    public void stopBrowser() {
        if (browser != null) {
            browser.stop();
            logger.info("Vibium browser stopped");
        }
    }

    // ── Navigation ────────────────────────────────────────────────────────────

    public void navigate(String url) {
        logger.info("navigate → {}", url);
        page.go(url);
    }

    public void waitForLoad() {
        page.waitForLoad();
    }

    public void waitForUrl(String pattern) {
        logger.info("waitForUrl: {}", pattern);
        int timeoutMs = ConfigReader.getInt("pageLoadTimeout");
        long deadline = System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() < deadline) {
            try {
                if (page.url().contains(pattern)) return;
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        throw new RuntimeException("Timed out waiting for URL to contain: " + pattern);
    }

    public String getCurrentUrl() {
        return page.url();
    }

    public String getPageTitle() {
        return page.title();
    }

    // ── Element interactions ──────────────────────────────────────────────────

    public void fill(String selector, String value) {
        logger.info("fill '{}' ← '{}'", selector, value);
        int timeout = ConfigReader.getInt("defaultTimeout");
        page.find(selector, new FindOptions().timeout(timeout)).fill(value);
    }

    public void click(String selector) {
        logger.info("click '{}'", selector);
        int timeout = ConfigReader.getInt("defaultTimeout");
        page.find(selector, new FindOptions().timeout(timeout)).click();
    }

    // ── Waiting ───────────────────────────────────────────────────────────────

    public void waitForElement(String selector) {
        waitForElement(selector, ConfigReader.getInt("defaultTimeout"));
    }

    public void waitForElement(String selector, int timeoutMs) {
        logger.debug("waitForElement '{}' ({}ms)", selector, timeoutMs);
        page.waitFor(selector, new FindOptions().timeout(timeoutMs));
    }

    // ── Reading content ───────────────────────────────────────────────────────

    public String getText(String selector) {
        return page.find(selector).text();
    }

    public String getValue(String selector) {
        return page.find(selector).value();
    }

    // ── Element state ─────────────────────────────────────────────────────────

    public boolean isVisible(String selector) {
        try {
            return page.find(selector).isVisible();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isEnabled(String selector) {
        try {
            return page.find(selector).isEnabled();
        } catch (Exception e) {
            return false;
        }
    }

    // ── JavaScript evaluation ─────────────────────────────────────────────────

    public Object evaluate(String expression) {
        logger.info("evaluate: {}", expression);
        try {
            return page.evaluate(expression);
        } catch (Exception e) {
            logger.warn("evaluate failed: {}", e.getMessage());
            return null;
        }
    }

    // ── Type (character-by-character) ─────────────────────────────────────────

    public void type(String selector, String value) {
        logger.info("type '{}' ← '{}'", selector, value);
        int timeout = ConfigReader.getInt("defaultTimeout");
        page.find(selector, new FindOptions().timeout(timeout)).type(value);
    }

    // ── Screenshot ────────────────────────────────────────────────────────────

    public void screenshot(String filePath) {
        logger.info("screenshot → {}", filePath);
        try {
            byte[] png = page.screenshot();
            File f = new File(filePath);
            if (f.getParentFile() != null) f.getParentFile().mkdirs();
            Files.write(Paths.get(filePath), png);
        } catch (Exception e) {
            logger.warn("Screenshot failed: {}", e.getMessage());
        }
    }
}
