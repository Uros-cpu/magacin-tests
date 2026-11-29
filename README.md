# Magacin – Automated Tests

[![Tests](https://github.com/Uros-cpu/magacin-tests/actions/workflows/tests.yml/badge.svg)](https://github.com/Uros-cpu/magacin-tests/actions/workflows/tests.yml)

End-to-end UI tests and REST API tests for **[Magacin](https://github.com/Uros-cpu/magacin-php)**, a warehouse management web app written in PHP + MySQL.

**58 tests** – 31 Selenium UI tests and 27 REST API tests – run automatically on every push with GitHub Actions.

## Tech stack

- **Java 17**, **Maven**
- **Selenium WebDriver 4** (Chrome, headless) with the **Page Object** pattern
- **JUnit 5**
- **REST Assured** (+ Jackson) for API tests
- **GitHub Actions** – MySQL 8 service container, PHP 8.2 built-in server, headless Chrome

## What is tested

### UI tests (Selenium) – 31

| Area | What is checked |
|---|---|
| Login (6) | admin and clerk login, wrong password, unknown user, logout, protected page redirects to login |
| Items (9) | create, code is uppercased, duplicate code rejected, invalid code rejected on the server, search, edit, delete, item with history cannot be deleted, low-stock highlighting |
| Stock receipts and issues (7) | receipt increases stock, issue decreases stock, **stock can never go below zero**, server rejects quantity 0, negative and decimal values even when browser validation is bypassed |
| History (2) | movements are listed newest first with user and note; a rejected issue is not recorded |
| Roles (7) | clerk does not see admin controls and gets 403 on admin pages, admin creates a user who can then log in, short password rejected on the server |

### API tests (REST Assured) – 27

| Area | What is checked |
|---|---|
| Authentication (5) | `401` without credentials (with `WWW-Authenticate` header), wrong password, unknown user, both roles can read, unknown route returns JSON `404` |
| Items (11) | `201` create, `403` for clerk, `409` duplicate code, `422` validation errors, get by id and `404`, search, items below minimum stock |
| Stock movements (11) | receipt and issue, `422` when issuing more than in stock (stock unchanged), invalid quantity and type, unknown item, history and `limit` |

**Concurrency test** – the app claims that two simultaneous issues can never push stock below zero (transaction + `SELECT ... FOR UPDATE`). The test puts 10 units in stock and sends **8 parallel requests** to issue 3 units each. Exactly 3 must succeed, 5 must be rejected with `422`, and the final stock must be 1.

## Project structure

```
src/test/java/rs/magacin/tests/
├── config/Config.java          settings from config.properties, overridable with -D
├── util/TestData.java          unique item codes and usernames for every test
├── ui/
│   ├── BaseUiTest.java         Chrome setup, logout before each test, screenshot on failure
│   ├── pages/                  Page Objects (LoginPage, ArtikliPage, KretanjePage, ...)
│   └── *Test.java              UI tests
└── api/
    ├── BaseApiTest.java        REST Assured setup and helpers
    └── Api*Test.java           API tests
src/test/resources/config.properties
sql/test-data.sql               test users (test_admin, test_magacioner)
ci/router.php                   router for the PHP built-in server (replaces api/.htaccess)
.github/workflows/tests.yml     CI pipeline
```

Every test creates its own data (e.g. item code `T-MI3K9Z2A-4`), so tests are independent of each other and of existing data in the database.

## Running locally

Requirements: JDK 17+, Maven (or Eclipse), Chrome, XAMPP.

1. Set up the app as described in the [Magacin README](https://github.com/Uros-cpu/magacin-php) so it runs at `http://localhost/magacin`.
2. Run `sql/test-data.sql` in phpMyAdmin to add the test users (password `Test1234!`, test only).
3. Run the tests:

   ```bash
   mvn test
   ```

   or in Eclipse: right-click `src/test/java` → **Run As → JUnit Test**.

Settings in `src/test/resources/config.properties` can be overridden from the command line:

```bash
mvn test -DbaseUrl=http://127.0.0.1:8080/magacin -Dheadless=false
```

Only the API tests (fast, no browser):

```bash
mvn test -Dtest="Api*Test"
```

## Continuous integration

On every push, the [workflow](.github/workflows/tests.yml):

1. starts a **MySQL 8** service container,
2. checks out this repository and the [magacin-php](https://github.com/Uros-cpu/magacin-php) app,
3. creates the database from the app's `schema.sql` and adds the test users,
4. starts the **PHP built-in server** with 4 workers (so the concurrency test really runs in parallel),
5. runs all tests in headless Chrome,
6. publishes a test report; on failure it uploads screenshots of failed UI tests and the PHP server log.

## Problems solved along the way

- **Chrome password manager blocked clicks.** After the first login, Chrome's "change your password" (leaked password) dialog blocked all further interaction in the shared browser. Fixed by disabling the password manager and leak detection through `ChromeOptions` preferences.
- **Flaky "unhandled inspector error".** While a page was being replaced, chromedriver sometimes returned this error instead of `StaleElementReferenceException`, so `ExpectedConditions.stalenessOf` failed randomly. Replaced it with a custom wait (`BasePage.waitUntilGone`) that retries on this error.
- **`ElementClickInterceptedException` caused by smooth scrolling.** Bootstrap 5 sets `scroll-behavior: smooth`, so the element was still moving when Selenium clicked it. Fixed by disabling smooth scrolling and scrolling the element to the center instantly before each click.
- **One browser per test class** instead of one per test, to keep the suite fast on a machine with 4 GB of RAM.

## Author

Uroš Pešić – [github.com/Uros-cpu](https://github.com/Uros-cpu)
