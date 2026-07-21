# Travel Portfolio QA Automation Framework

Final project for the Java Automation Bootcamp. This framework:

1. Logs in to the application through the UI (Selenium + Page Object Model).
2. Verifies the login actually succeeded (checks a post-login page element).
3. Connects to the application's SQL database via JDBC.
4. Looks up the same user in the **main** table.
5. Checks every configured **linked/child table** for rows belonging to that
   user (bookings, payments, reviews, or whatever your schema calls them).
6. Reports everything — pass/fail, query results, and screenshots on
   failure — to an HTML report.

It also includes a separate **API testing** layer (REST Assured) against
two public REST APIs, covering status codes, JSON body assertions, and
response deserialization — independent of the UI/DB tests above.

It's configured out of the box to run against **SauceDemo**
(https://www.saucedemo.com/), a public demo app built for exactly this
kind of UI automation practice, paired with a **local SQL Server database**
that models what a real backend for an app like it would look like (see
section 3 for why — no public demo site exposes its real database).
Everything is still driven from `config.properties`, so you can point it
at a different app later with no code changes.

---

## 1. Project layout

```
travel-portfolio-qa-framework/
├── pom.xml                          # Maven build, all dependencies
├── db/seed.sql                      # Optional: schema + test data for a local DB
├── .github/workflows/ci.yml         # CI/CD pipeline (GitHub Actions)
└── src/test/
    ├── java/com/travelportfolio/qa/
    │   ├── base/         DriverFactory, BaseTest (WebDriver lifecycle)
    │   ├── config/       ConfigReader (loads config.properties)
    │   ├── db/           DatabaseManager (JDBC: main + linked tables)
    │   ├── listeners/    TestLifecycleExtension (JUnit5 -> ExtentReports)
    │   ├── model/        LoginCase (JSON test-data POJO)
    │   │   └── api/      PokemonResponse, WeatherResponse (API response POJOs)
    │   ├── pages/        LoginPage, DashboardPage (Page Object Model)
    │   ├── tests/        LoginTest, UserDataValidationTest
    │   │   └── api/      PokemonApiTest, WeatherApiTest
    │   └── utils/        TestDataReader, ScreenshotUtil, ExtentManager
    └── resources/
        ├── config.properties        # <-- EDIT THIS to point at your app/DB
        └── testdata/login_data.json # data-driven login cases
```

## 2. Prerequisites

- JDK 17+
- Maven 3.9+
- Google Chrome installed locally (WebDriverManager downloads the matching
  driver automatically — no manual chromedriver setup needed)
- Network access to your application and database from wherever you run
  the tests

## 3. Local development database (optional)

If you don't have a SQL Server instance to point at yet, you can run one
locally in Docker — including on Apple Silicon Macs via Microsoft's
Azure SQL Edge image, which is T-SQL-compatible with SQL Server for
everything this project does.

```bash
# Apple Silicon (M1/M2/M3/M4):
docker run \
  -e "ACCEPT_EULA=Y" \
  -e "MSSQL_SA_PASSWORD=YourStrong@Passw0rd1" \
  -p 1433:1433 \
  --name travel-portfolio-sql \
  -d mcr.microsoft.com/azure-sql-edge

# Intel Mac / Windows / Linux:
docker run \
  -e "ACCEPT_EULA=Y" \
  -e "MSSQL_SA_PASSWORD=YourStrong@Passw0rd1" \
  -p 1433:1433 \
  --name travel-portfolio-sql \
  -d mcr.microsoft.com/mssql/server:2022-latest
```

Then create the schema and seed a couple of test users by running
`db/seed.sql` against it (via Azure Data Studio, DBeaver, or any SQL
client that speaks TDS). It creates `travel_portfolio` with `users`,
`bookings`, `payments`, and `reviews` tables, and seeds:

- `standard_user` — has one row in every linked table (matches
  `TARGET_USERNAME` in `UserDataValidationTest` and the
  `valid_standard_user` case in `login_data.json`)
- `problem_user` — exists but has no linked rows (matches
  `valid_problem_user`)

Once seeded, point `config.properties` at it:

```properties
db.url=jdbc:sqlserver://localhost:1433;databaseName=travel_portfolio;encrypt=true;trustServerCertificate=true
db.username=sa
db.password=YourStrong@Passw0rd1
db.driver=com.microsoft.sqlserver.jdbc.SQLServerDriver
```

`sa` is fine for a disposable local container; never use it against a
real environment.

To stop/start the container later: `docker stop travel-portfolio-sql` /
`docker start travel-portfolio-sql`.

## 4. Configuration — already set up for SauceDemo

`src/test/resources/config.properties` already points at SauceDemo with
working locators, and at the local database from section 3. You shouldn't
need to change anything to get a first run working. If you later swap to a
different app, this is everything you'd update:

| Setting | What to change it to |
|---|---|
| `app.base.url` | Your login page URL |
| `locator.username`, `locator.password`, `locator.loginButton`, `locator.errorMessage`, `locator.postLoginIndicator` | CSS selectors from your app's actual HTML (open DevTools → inspect the login form) |
| `db.url`, `db.username`, `db.password`, `db.driver` | Your database connection details |
| `db.main.table`, `db.main.pkColumn`, `db.main.usernameColumn` | Your users table and its columns |
| `db.linked.tables` | Comma list of `table:foreignKeyColumn` pairs for every child table you want checked |

You'd also update the two test-target constants in
`UserDataValidationTest.java` (`TARGET_USERNAME`, `TARGET_PASSWORD`) to a
real account that exists in your test database.

### Using a different database engine later

The project ships wired up for **Microsoft SQL Server**. If you ever need
to point it at a different engine instead:

1. In `pom.xml`, replace the `mssql-jdbc` dependency with the right one
   (`mysql:mysql-connector-j`, `org.postgresql:postgresql`,
   `com.oracle.database.jdbc:ojdbc11`, etc.).
2. Update `db.driver` and the `jdbc:...` prefix/params in `db.url`
   accordingly.

No other code changes are needed — `DatabaseManager` talks to the
`Connection` interface, not a vendor-specific API, and none of the SQL in
this project uses SQL Server-specific syntax.

## 5. Run it

```bash
mvn clean test
```

- Test report: `test-output/reports/automation-report.html`
- Failure screenshots: `test-output/screenshots/`

Run headless (useful for CI or a quick full-suite check):

```bash
mvn clean test -Dheadless=true
```
(or set `headless=true` directly in `config.properties`)

## 6. What each test class demonstrates

- **`LoginTest`** — data-driven UI testing. One test method, five cases from
  `login_data.json` (valid login, valid login with no bookings, wrong
  password, unknown username, empty fields), each producing its own row in
  the report.
- **`UserDataValidationTest`** — the core deliverable. Logs in as a real
  user, verifies the UI state, then queries the database to confirm the
  main-table record exists and reports what's in every linked table for
  that user. Also includes a negative case (a made-up username has no
  main-table row) to show the check isn't a rubber stamp.
- **`PokemonApiTest`** / **`WeatherApiTest`** — API-layer testing (REST
  Assured) against two free public REST APIs, entirely independent of the
  browser/DB layers. Cover status codes, JSON body assertions (including a
  nested object for the weather response), response-to-POJO
  deserialization, and a negative case per API (unknown pokemon → 404,
  invalid latitude → 4xx).

## 7. CI/CD

`.github/workflows/ci.yml` runs the full suite on every push/PR, headless,
using GitHub Actions secrets (`APP_BASE_URL`, `DB_URL`, `DB_USERNAME`,
`DB_PASSWORD`) instead of any credentials in the repo. `ConfigReader`
automatically prefers an environment variable over the value in
`config.properties` when one is set (e.g. `DB_PASSWORD` overrides
`db.password`), so the same code runs locally and in CI without edits.

The HTML report and any failure screenshots are uploaded as workflow
artifacts on every run, pass or fail.

## 8. How this maps to the bootcamp syllabus

| Syllabus topic | Where it shows up |
|---|---|
| Page Object Model / locators | `pages/LoginPage.java`, `pages/DashboardPage.java` |
| UI Automation (page object, steps, test case) | `tests/LoginTest.java` |
| Test data driven (JSON) | `testdata/login_data.json`, `TestDataReader`, `LoginCase` |
| Debugging / Reporting (screenshots) | `TestLifecycleExtension`, `ScreenshotUtil`, `ExtentManager` |
| Database | `db/DatabaseManager.java`, `UserDataValidationTest` |
| API | `tests/api/PokemonApiTest.java`, `tests/api/WeatherApiTest.java`, `model/api/` (REST Assured + Jackson) |
| CI/CD, YAML workflows, secrets & variables, scheduling | `.github/workflows/ci.yml` |
| OOP (class, interface, inheritance) | `BaseTest` (abstract class), `AutoCloseable` on `DatabaseManager`, Page Object composition |
| Exception handling | `ConfigReader`, `DatabaseManager` (checked exceptions wrapped, connections always closed) |
| File I/O | `TestDataReader` (JSON), `ScreenshotUtil` (PNG files) |

## 9. Presentation-day notes

For the "Team Contributions" section, this codebase splits cleanly into
independent areas of ownership if your group wants to divide it up:

- **UI automation & Page Objects** — `pages/`, `LoginTest`
- **Database layer** — `db/DatabaseManager.java`, `UserDataValidationTest`
- **API testing** — `tests/api/`, `model/api/`
- **Framework/config/data-driven design** — `config/`, `model/`, `utils/TestDataReader`
- **Reporting & CI/CD** — `listeners/`, `utils/ExtentManager`, `.github/workflows/ci.yml`

For the live demo, `UserDataValidationTest.loggedInUserDataIsConsistentAcrossUiAndDatabase`
is the strongest scenario to run live — it visibly ties the UI action to a
real database state change/lookup rather than just checking a page element,
which is the "solve, don't just show" angle the guidelines call out.

**A ready-made "Challenges & Mitigation" talking point:** the project's SUT
is a public demo app (SauceDemo), and no public site — for very good
security reasons — exposes direct database access to its real backend.
The mitigation was to pair the public UI target with a local SQL Server
database seeded to model that backend's data for the same test user,
which is what actually let the database-validation layer of the project
get built and demonstrated at all. Worth stating explicitly rather than
hoping nobody asks about it.

### Ideas if you want to go further (optional/advanced)

- Extend the API layer into a true three-way cross-check: if your actual
  app has a REST API in front of its database, hit that instead of (or
  alongside) the public demo APIs, and assert the same user's data agrees
  across UI, API, and DB.
- Add a **negative security case** to the DB layer, e.g. assert that a
  username containing `' OR '1'='1` returns zero rows, demonstrating the
  PreparedStatement usage is actually protecting against injection.
- Wire in **Octane** (per the syllabus) if your bootcamp's environment has
  it configured, to push results into a shared test-management view.
