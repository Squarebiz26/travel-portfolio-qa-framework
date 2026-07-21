package com.travelportfolio.qa.tests;

import com.aventstack.extentreports.Status;
import com.travelportfolio.qa.base.BaseTest;
import com.travelportfolio.qa.config.ConfigReader;
import com.travelportfolio.qa.db.DatabaseManager;
import com.travelportfolio.qa.pages.DashboardPage;
import com.travelportfolio.qa.pages.LoginPage;
import com.travelportfolio.qa.utils.ExtentManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * End-to-end cross-layer validation -- the centerpiece of this project:
 *
 *   1. Log in through the UI as a real user (Selenium + Page Object Model).
 *   2. Verify the login succeeded (post-login indicator element).
 *   3. Connect to the database and confirm that same username exists in
 *      the main table (db.main.table in config.properties).
 *   4. Walk every configured linked/child table (db.linked.tables) and
 *      report what rows -- if any -- belong to that user.
 *
 * This is what proves the UI action and the backend state actually agree,
 * rather than just checking the UI in isolation.
 */
@DisplayName("Cross-Layer Validation: UI Login + Database Records")
class UserDataValidationTest extends BaseTest {

    // SauceDemo's standard, fully-working test account. The local database
    // (see db/seed.sql) seeds a matching 'standard_user' row so this test
    // demonstrates the UI-login-to-DB-record pairing end to end.
    private static final String TARGET_USERNAME = "standard_user";
    private static final String TARGET_PASSWORD = "secret_sauce";

    private DatabaseManager db;

    @BeforeEach
    void openDbConnection() {
        db = new DatabaseManager().connect();
    }

    @AfterEach
    void closeDbConnection() {
        if (db != null) {
            db.close();
        }
    }

    @Test
    @DisplayName("Logged-in user exists in main table and linked tables are checked")
    void loggedInUserDataIsConsistentAcrossUiAndDatabase() {
        // ---- Step 1: UI login ----
        LoginPage loginPage = new LoginPage(getDriver()).open();
        loginPage.login(TARGET_USERNAME, TARGET_PASSWORD);

        // ---- Step 2: login verification ----
        DashboardPage dashboard = new DashboardPage(getDriver());
        assertTrue(dashboard.isLoginSuccessful(),
                "UI login must succeed before the database can be meaningfully validated.");
        log(Status.PASS, "UI login verified for user: " + TARGET_USERNAME);

        // ---- Step 3: main table check ----
        Optional<Map<String, Object>> userRecord = db.getMainUserRecord(TARGET_USERNAME);
        assertTrue(userRecord.isPresent(),
                "Expected a row in " + ConfigReader.get("db.main.table")
                        + " for username '" + TARGET_USERNAME + "', found none.");

        Map<String, Object> user = userRecord.get();
        log(Status.PASS, "Main table record found: " + user);

        Object primaryKey = user.get(ConfigReader.get("db.main.pkColumn"));
        assertNotNull(primaryKey,
                "Main table row is missing the configured primary key column: "
                        + ConfigReader.get("db.main.pkColumn"));

        // ---- Step 4: linked/child table check ----
        Map<String, List<Map<String, Object>>> linkedRecords = db.getLinkedRecords(primaryKey);

        if (linkedRecords.isEmpty()) {
            log(Status.WARNING, "No linked tables configured in db.linked.tables -- "
                    + "only the main table was checked.");
        }

        linkedRecords.forEach((table, rows) -> {
            log(Status.INFO, "Table '" + table + "': " + rows.size() + " row(s) found for user "
                    + TARGET_USERNAME + ".");
            rows.forEach(row -> log(Status.INFO, "  -> " + row));
        });
    }

    @Test
    @DisplayName("Non-existent username has no main table record (negative case)")
    void unknownUserHasNoMainTableRecord() {
        String bogusUsername = "definitely_not_a_real_user_" + System.currentTimeMillis();
        Optional<Map<String, Object>> userRecord = db.getMainUserRecord(bogusUsername);
        assertFalse(userRecord.isPresent(),
                "A random, never-created username unexpectedly matched a row in "
                        + ConfigReader.get("db.main.table") + ".");
        log(Status.PASS, "Confirmed no main-table record exists for a non-existent username.");
    }

    private void log(Status status, String message) {
        var test = ExtentManager.getTest();
        if (test != null) {
            test.log(status, message);
        }
    }
}
