package com.sts.automation.Util;

import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class ReportListener implements ITestListener {

    @Override
    public void onStart(ITestContext context) {
        // Runs once before the test suite starts
        ReportUtil.initReport("Automation Test Report");
    }

    @Override
    public void onFinish(ITestContext context) {
        // Runs once after the test suite finishes
        ReportUtil.flushReport();
    }

    @Override
    public void onTestStart(ITestResult result) {
        // Start reporting for each test
        String testName = result.getMethod().getMethodName();
        ReportUtil.startTest(testName);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ReportUtil.logPass("✅ Test Passed: " + result.getMethod().getMethodName());
        ReportUtil.endTest();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ReportUtil.logFail("❌ Test Failed: " + result.getMethod().getMethodName()
                + " | Reason: " + result.getThrowable());
        ReportUtil.endTest();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ReportUtil.logSkip("⚠️ Test Skipped: " + result.getMethod().getMethodName());
        ReportUtil.endTest();
    }

    // Optional: You can leave onTestFailedButWithinSuccessPercentage & onTestFailedWithTimeout empty
}
