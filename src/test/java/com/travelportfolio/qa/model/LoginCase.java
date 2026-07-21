package com.travelportfolio.qa.model;

/**
 * Maps one entry of testdata/login_data.json.
 */
public class LoginCase {

    private String caseName;
    private String username;
    private String password;
    private String expectedResult; // "SUCCESS" or "FAILURE"

    public LoginCase() {
        // required by Jackson
    }

    public String getCaseName() {
        return caseName;
    }

    public void setCaseName(String caseName) {
        this.caseName = caseName;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getExpectedResult() {
        return expectedResult;
    }

    public void setExpectedResult(String expectedResult) {
        this.expectedResult = expectedResult;
    }

    public boolean expectsSuccess() {
        return "SUCCESS".equalsIgnoreCase(expectedResult);
    }

    @Override
    public String toString() {
        // Used as the JUnit 5 @ParameterizedTest display name - keep it readable.
        return caseName + " [" + username + "]";
    }
}
