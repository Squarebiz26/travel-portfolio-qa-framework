package com.travelportfolio.qa.base;

import com.travelportfolio.qa.listeners.TestLifecycleExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.WebDriver;

/**
 * All UI test classes extend this. It owns the WebDriver lifecycle so
 * individual test classes only deal with page objects, not driver plumbing.
 */
@ExtendWith(TestLifecycleExtension.class)
public abstract class BaseTest {

    private WebDriver driver;

    @BeforeEach
    void setUpDriver() {
        driver = DriverFactory.createDriver();
    }

    @AfterEach
    void tearDownDriver() {
        if (driver != null) {
            driver.quit();
        }
    }

    public WebDriver getDriver() {
        return driver;
    }
}
