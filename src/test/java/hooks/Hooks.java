package hooks;

import io.cucumber.java.After;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Before;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.Scenario;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import utils.ConfigReader;
import utils.ReportUtils;
import utils.ScenarioContext;
import utils.VibiumDriver;

/**
 * Cucumber lifecycle hooks — run before/after each Scenario and the full Suite.
 *
 * Dependency injection via PicoContainer: VibiumDriver and ScenarioContext are
 * instantiated once per scenario and shared with step definition classes.
 */
public class Hooks {

    private static final Logger logger = LogManager.getLogger(Hooks.class);

    private final VibiumDriver driver;
    private final ScenarioContext scenarioContext;

    public Hooks(VibiumDriver driver, ScenarioContext scenarioContext) {
        this.driver          = driver;
        this.scenarioContext = scenarioContext;
    }

    // ── Suite-level ───────────────────────────────────────────────────────────

    @BeforeAll
    public static void globalSetup() {
        logger.info("=== Vibium Automation Suite Starting ===");
        ReportUtils.initReport();
    }

    @AfterAll
    public static void globalTeardown() {
        ReportUtils.flushReport();
        logger.info("=== Vibium Automation Suite Complete ===");
    }

    // ── Scenario-level ────────────────────────────────────────────────────────

    @Before(order = 1)
    public void beforeScenario(Scenario scenario) {
        logger.info("--- Starting Scenario: {} ---", scenario.getName());
        ReportUtils.startTest(scenario.getName(), "Tags: " + scenario.getSourceTagNames());

        scenarioContext.init(scenario);

        driver.startBrowser();

        if (ConfigReader.getBoolean("headless")) {
            logger.info("Running in headless mode");
        }
    }

    @After(order = 1)
    public void afterScenario(Scenario scenario) {
        if (scenario.isFailed()) {
            logger.error("Scenario FAILED: {}", scenario.getName());
            String screenshotPath = "reports/screenshots/failure_"
                    + scenario.getName().replaceAll("[^a-zA-Z0-9]", "_")
                    + "_" + System.currentTimeMillis() + ".png";
            try {
                driver.screenshot(screenshotPath);
                ReportUtils.attachScreenshot(screenshotPath);
                ReportUtils.logFail("Scenario failed — screenshot saved: " + screenshotPath);
            } catch (Exception e) {
                logger.warn("Could not capture failure screenshot: {}", e.getMessage());
            }
        } else {
            logger.info("Scenario PASSED: {}", scenario.getName());
            ReportUtils.logPass("Scenario passed: " + scenario.getName());
        }

        try {
            driver.stopBrowser();
        } catch (Exception e) {
            logger.warn("Could not stop browser cleanly: {}", e.getMessage());
        }

        logger.info("--- Finished Scenario: {} ---", scenario.getName());
    }
}
