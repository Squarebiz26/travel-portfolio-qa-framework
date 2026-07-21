package com.travelportfolio.qa.pages;

import com.travelportfolio.qa.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object Model for the application's login screen.
 * Locators are pulled from config.properties so they can be updated in one
 * place if the real app's markup changes -- no need to touch test code.
 */
public class LoginPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By usernameField = By.cssSelector(ConfigReader.get("locator.username"));
    private final By passwordField = By.cssSelector(ConfigReader.get("locator.password"));
    private final By loginButton = By.cssSelector(ConfigReader.get("locator.loginButton"));
    private final By errorMessage = By.cssSelector(ConfigReader.get("locator.errorMessage"));

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver,
                Duration.ofSeconds(ConfigReader.getInt("explicit.wait.seconds", 15)));
    }

    public LoginPage open() {
        driver.get(ConfigReader.get("app.base.url"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(usernameField));
        return this;
    }

    public LoginPage enterUsername(String username) {
        WebElement field = wait.until(ExpectedConditions.elementToBeClickable(usernameField));
        field.clear();
        field.sendKeys(username);
        return this;
    }

    public LoginPage enterPassword(String password) {
        WebElement field = wait.until(ExpectedConditions.elementToBeClickable(passwordField));
        field.clear();
        field.sendKeys(password);
        return this;
    }

    public void clickLogin() {
        wait.until(ExpectedConditions.elementToBeClickable(loginButton)).click();
    }

    /**
     * Convenience method combining the three steps above -- what most
     * test cases will call.
     */
    public void login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
    }

    public boolean isErrorMessageDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(errorMessage)).isDisplayed();
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }

    public String getErrorMessageText() {
        return driver.findElement(errorMessage).getText();
    }
}
