package com.travelportfolio.qa.utils;

import com.travelportfolio.qa.config.ConfigReader;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;

public final class ScreenshotUtil {

    private ScreenshotUtil() {
    }

    /**
     * Captures a screenshot and returns the path it was written to, for
     * embedding in the ExtentReports output. Used both on test failure
     * (for debugging) and on key checkpoints (for the report).
     */
    public static String capture(WebDriver driver, String testName) {
        try {
            Path outputDir = Path.of(ConfigReader.get("screenshot.output.dir", "test-output/screenshots"));
            Files.createDirectories(outputDir);

            String timestamp = java.time.LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String fileName = testName.replaceAll("[^a-zA-Z0-9_-]", "_") + "_" + timestamp + ".png";
            Path target = outputDir.resolve(fileName);

            File source = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Files.copy(source.toPath(), target);
            return target.toString();
        } catch (IOException e) {
            System.err.println("Warning: failed to capture screenshot: " + e.getMessage());
            return null;
        }
    }
}
