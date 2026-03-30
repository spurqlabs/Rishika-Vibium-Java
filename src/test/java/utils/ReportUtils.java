package utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Manages ExtentReports lifecycle and per-test ExtentTest instances.
 * Thread-safe via ThreadLocal for parallel execution support.
 */
public class ReportUtils {

    private static final Logger logger = LogManager.getLogger(ReportUtils.class);
    private static ExtentReports extentReports;
    private static final ThreadLocal<ExtentTest> extentTest = new ThreadLocal<>();

    public static synchronized void initReport() {
        if (extentReports == null) {
            String reportsDir = ConfigReader.get("reportsDir");
            new File(reportsDir).mkdirs();

            String timestamp = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String reportPath = reportsDir + "/extent-report-" + timestamp + ".html";

            ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath);
            sparkReporter.config().setTheme(Theme.STANDARD);
            sparkReporter.config().setDocumentTitle("Vibium Automation Report");
            sparkReporter.config().setReportName("OrangeHRM Login Test Results");

            extentReports = new ExtentReports();
            extentReports.attachReporter(sparkReporter);
            extentReports.setSystemInfo("Environment", ConfigReader.get("environment"));
            extentReports.setSystemInfo("Base URL", ConfigReader.get("baseUrl"));
            extentReports.setSystemInfo("Browser", ConfigReader.get("browser"));

            logger.info("ExtentReport initialised at: {}", reportPath);
        }
    }

    public static void startTest(String testName, String description) {
        ExtentTest test = extentReports.createTest(testName, description);
        extentTest.set(test);
        logger.info("Started test: {}", testName);
    }

    public static ExtentTest getTest() {
        return extentTest.get();
    }

    public static void logInfo(String message) {
        if (extentTest.get() != null) {
            extentTest.get().info(message);
        }
        logger.info(message);
    }

    public static void logPass(String message) {
        if (extentTest.get() != null) {
            extentTest.get().pass(message);
        }
        logger.info("PASS: {}", message);
    }

    public static void logFail(String message) {
        if (extentTest.get() != null) {
            extentTest.get().fail(message);
        }
        logger.error("FAIL: {}", message);
    }

    public static void attachScreenshot(String screenshotPath) {
        if (extentTest.get() != null) {
            try {
                extentTest.get().addScreenCaptureFromPath(screenshotPath);
            } catch (Exception e) {
                logger.warn("Could not attach screenshot: {}", e.getMessage());
            }
        }
    }

    public static synchronized void flushReport() {
        if (extentReports != null) {
            extentReports.flush();
            logger.info("ExtentReport flushed.");
        }
    }
}
