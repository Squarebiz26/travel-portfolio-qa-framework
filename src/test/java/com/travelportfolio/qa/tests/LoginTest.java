package com.travelportfolio.qa.tests;

import com.travelportfolio.qa.base.BaseTest;
import com.travelportfolio.qa.model.LoginCase;
import com.travelportfolio.qa.pages.DashboardPage;
import com.travelportfolio.qa.pages.LoginPage;
import com.travelportfolio.qa.utils.TestDataReader;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * UI layer: login + login verification, driven off testdata/login_data.json
 * so valid, invalid-password, unknown-user, and empty-field cases all run
 * through the same page object without duplicated test methods.
 */
@DisplayName("Login and Login Verification")
class LoginTest extends BaseTest {

    static Stream<LoginCase> loginCases() {
        List<LoginCase> cases = TestDataReader.readLoginCases("testdata/login_data.json");
        return cases.stream();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("loginCases")
    @DisplayName("Login attempt matches expected outcome")
    void loginAttemptMatchesExpectedOutcome(LoginCase testCase) {
        LoginPage loginPage = new LoginPage(getDriver()).open();
        loginPage.login(testCase.getUsername(), testCase.getPassword());

        if (testCase.expectsSuccess()) {
            DashboardPage dashboard = new DashboardPage(getDriver());
            assertTrue(dashboard.isLoginSuccessful(),
                    "Expected login to succeed for case: " + testCase);
        } else {
            assertFalse(new DashboardPage(getDriver()).isLoginSuccessful(),
                    "Login unexpectedly succeeded for case: " + testCase);
            assertTrue(loginPage.isErrorMessageDisplayed(),
                    "Expected a visible error message for case: " + testCase);
        }
    }
}
