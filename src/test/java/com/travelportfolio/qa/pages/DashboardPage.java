package com.travelportfolio.qa.pages;

import com.travelportfolio.qa.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Represents whatever screen the user lands on immediately after a
 * successful login. Used purely as the "login verification" checkpoint --
 * update locator.postLoginIndicator in config.properties to match a real,
 * reliably-present element in your app (welcome banner, avatar, logout
 * link, etc.).
 */
public class DashboardPage {

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final By postLoginIndicator = By.cssSelector(ConfigReader.get("locator.postLoginIndicator"));

    public DashboardPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver,
                Duration.ofSeconds(ConfigReader.getInt("explicit.wait.seconds", 15)));
    }

    public boolean isLoginSuccessful() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(postLoginIndicator)).isDisplayed();
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }
}
