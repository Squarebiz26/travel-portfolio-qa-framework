package com.travelportfolio.qa.listeners;

import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.travelportfolio.qa.base.BaseTest;
import com.travelportfolio.qa.utils.ExtentManager;
import com.travelportfolio.qa.utils.ScreenshotUtil;
import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;

/**
 * Bridges JUnit 5's test lifecycle to ExtentReports:
 *   - BeforeEach: opens a new entry in the report.
 *   - On failure: grabs a screenshot (if the test extends BaseTest, i.e.
 *     has a live WebDriver) and embeds it, matching the bootcamp's
 *     "Reporting (screenshot, videos)" module.
 *   - AfterAll: flushes the report to disk once per test class.
 */
public class TestLifecycleExtension implements BeforeEachCallback, AfterEachCallback,
        TestWatcher, AfterAllCallback {

    @Override
    public void beforeEach(ExtensionContext context) {
        String testName = context.getDisplayName();
        ExtentManager.startTest(testName, context.getTestMethod()
                .map(m -> m.getDeclaringClass().getSimpleName())
                .orElse(""));
    }

    @Override
    public void testSuccessful(ExtensionContext context) {
        var test = ExtentManager.getTest();
        if (test != null) {
            test.log(Status.PASS, "Test passed.");
        }
    }

    @Override
    public void testFailed(ExtensionContext context, Throwable cause) {
        var test = ExtentManager.getTest();
        if (test == null) {
            return;
        }
        test.log(Status.FAIL, "Test failed: " + cause.getMessage());

        Object instance = context.getTestInstance().orElse(null);
        if (instance instanceof BaseTest baseTest && baseTest.getDriver() != null) {
            String path = ScreenshotUtil.capture(baseTest.getDriver(), context.getDisplayName());
            if (path != null) {
                try {
                    test.fail("Screenshot on failure",
                            MediaEntityBuilder.createScreenCaptureFromPath(path).build());
                } catch (Exception e) {
                    test.log(Status.WARNING, "Could not attach screenshot: " + e.getMessage());
                }
            }
        }
    }

    @Override
    public void testAborted(ExtensionContext context, Throwable cause) {
        var test = ExtentManager.getTest();
        if (test != null) {
            test.log(Status.SKIP, "Test aborted: " + cause.getMessage());
        }
    }

    @Override
    public void afterEach(ExtensionContext context) {
        // Intentionally empty -- pass/fail logging happens in the TestWatcher
        // callbacks above, which fire after afterEach in JUnit 5's ordering.
    }

    @Override
    public void afterAll(ExtensionContext context) {
        ExtentManager.flush();
    }
}
