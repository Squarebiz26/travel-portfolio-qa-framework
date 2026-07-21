package com.travelportfolio.qa.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.travelportfolio.qa.config.ConfigReader;

import java.nio.file.Path;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

/**
 * Wraps ExtentReports as a single instance shared across the whole test
 * run, with a per-test-thread ExtentTest so parallel execution (if you
 * enable it later) stays report-safe.
 */
public final class ExtentManager {

    private static ExtentReports extent;
    private static final Map<Long, ExtentTest> TEST_MAP = new ConcurrentHashMap<>();

    private ExtentManager() {
    }

    public static synchronized ExtentReports getInstance() {
        if (extent == null) {
            Path reportDir = Path.of(ConfigReader.get("report.output.dir", "test-output/reports"));
            reportDir.toFile().mkdirs();
            ExtentSparkReporter reporter = new ExtentSparkReporter(
                    reportDir.resolve("automation-report.html").toString());
            reporter.config().setDocumentTitle("Travel Portfolio QA Automation Report");
            reporter.config().setReportName("Login + Database Validation Suite");

            extent = new ExtentReports();
            extent.attachReporter(reporter);
            extent.setSystemInfo("Project", "Travel Portfolio QA Automation Framework");
        }
        return extent;
    }

    public static ExtentTest startTest(String name, String description) {
        ExtentTest test = getInstance().createTest(name, description);
        TEST_MAP.put(Thread.currentThread().getId(), test);
        return test;
    }

    public static ExtentTest getTest() {
        return TEST_MAP.get(Thread.currentThread().getId());
    }

    public static void flush() {
        if (extent != null) {
            extent.flush();
        }
    }
}
