package com.sts.automation.Util;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Utility class for managing ExtentReports across the framework.
 * Thread-safe for parallel execution.
 */
public class ReportUtil {

    private static ExtentReports extent;
    private static ThreadLocal<ExtentTest> test = new ThreadLocal<>();

    private ReportUtil() {
        // prevent instantiation
    }

    /**
     * Initialize ExtentReports with Spark reporter.
     *
     * @param reportName Name of the report
     */
    public static void initReport(String reportName) {
        if (extent == null) {
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String reportPath = System.getProperty("user.dir") + File.separator +
                    "reports" + File.separator + "TestReport_" + timeStamp + ".html";

            ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath);
            sparkReporter.config().setReportName(reportName);
            sparkReporter.config().setDocumentTitle("Automation Execution Report");

            extent = new ExtentReports();
            extent.attachReporter(sparkReporter);
            extent.setSystemInfo("Framework", "Java + Selenium/Appium + TestNG");
            extent.setSystemInfo("Tester", "Kevin");
        }
    }

    /**
     * Flush the report after execution.
     */
    public static void flushReport() {
        if (extent != null) {
            extent.flush();
        }
    }

    /**
     * Start a new test in the report.
     *
     * @param testName Name of the test case
     */
    public static void startTest(String testName) {
        if (extent == null) {
            initReport("Automation Test Report");
        }
        ExtentTest extentTest = extent.createTest(testName);
        test.set(extentTest);
    }

    private static ExtentTest getCurrentTest() {
        ExtentTest current = test.get();
        if (current == null) {
            if (extent == null) {
                initReport("Automation Test Report");
            }
            current = extent.createTest("Unscoped Test");
            test.set(current);
        }
        return current;
    }

    /**
     * End the current test.
     */
    public static void endTest() {
        test.remove(); // clear thread local reference
    }

    /**
     * Log PASS status with optional screenshot.
     *
     * @param message         Message to log
     * @param screenshotPath  Screenshot file path (nullable)
     */
    public static void logPass(String message, String screenshotPath) {
        try {
            if (screenshotPath != null) {
                getCurrentTest().pass(message,
                        MediaEntityBuilder.createScreenCaptureFromPath(screenshotPath).build());
            } else {
                getCurrentTest().pass(message);
            }
        } catch (Exception e) {
            getCurrentTest().warning("Failed to log pass: " + e.getMessage());
        }
    }

    /**
     * Overloaded: Log PASS without screenshot.
     */
    public static void logPass(String message) {
        logPass(message, null);
    }

    /**
     * Log FAIL status with optional screenshot.
     *
     * @param message         Message to log
     * @param screenshotPath  Screenshot file path (nullable)
     */
    public static void logFail(String message, String screenshotPath) {
        try {
            if (screenshotPath != null) {
                getCurrentTest().fail(message,
                        MediaEntityBuilder.createScreenCaptureFromPath(screenshotPath).build());
            } else {
                getCurrentTest().fail(message);
            }
        } catch (Exception e) {
            getCurrentTest().warning("Failed to log fail: " + e.getMessage());
        }
    }

    /**
     * Overloaded: Log FAIL without screenshot.
     */
    public static void logFail(String message) {
        logFail(message, null);
    }

    /**
     * Log SKIP status.
     *
     * @param message Message to log
     */
    public static void logSkip(String message) {
        getCurrentTest().skip(message);
    }

    /**
     * Log INFO status.
     *
     * @param message Info message
     */
    public static void logInfo(String message) {
        getCurrentTest().info(message);
    }

    /**
     * Attach screenshot manually.
     *
     * @param screenshotPath Path to screenshot file
     */
    public static void attachScreenshot(String screenshotPath) {
        try {
            getCurrentTest().info("Screenshot",
                    MediaEntityBuilder.createScreenCaptureFromPath(screenshotPath).build());
        } catch (Exception e) {
            getCurrentTest().warning("Failed to attach screenshot: " + e.getMessage());
        }
    }
}
