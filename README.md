# Hybrid Web + Mobile Automation Framework (Java)

A single Java/Maven/TestNG framework that drives **both** browser (Selenium)
and native mobile (Appium) tests through one `WebDriver`-typed abstraction.
`AppiumDriver` (Android/iOS) implements Selenium's `WebDriver` interface, so
`DriverFactory` hands every page object / test the same contract regardless
of target platform — that's what makes this "hybrid" rather than two
frameworks glued together.

## Stack

| Concern       | Tool                                  |
|---------------|----------------------------------------|
| Web driver    | Selenium 4 + WebDriverManager          |
| Mobile driver | Appium Java Client 9 (UiAutomator2 / XCUITest) |
| Test runner   | TestNG                                 |
| Build         | Maven                                  |
| Reporting     | Allure (TestNG adapter)                |
| Logging       | Log4j2                                 |

## Project layout

```
src/main/java/com/hybridframework/
  config/        ConfigManager        # config.properties + -D overrides
  core/          DriverFactory, Platform
  pages/web/     BaseWebPage, LoginPage, InventoryPage
  pages/mobile/  BaseMobileScreen, SettingsScreen
  utils/         Waits
src/test/java/com/hybridframework/
  base/          BaseTest             # creates/quits the right driver per @Parameter
  web/           LoginTest            # saucedemo.com
  mobile/        SettingsSearchTest   # Android Settings app (no APK needed)
```

## Prerequisites

- JDK 17+, Maven 3.9+
- Chrome (for web tests)
- For mobile tests: Appium server (`npm i -g appium && appium`), an Android
  emulator or device with the Settings app, and `UiAutomator2` driver
  installed (`appium driver install uiautomator2`)

## Running tests

```bash
# Everything (web + mobile, per testng.xml)
mvn test

# Web only, headless
mvn test -Dgroups=web -Dweb.headless=true

# Mobile only (requires Appium server running on 127.0.0.1:4723)
mvn test -Dgroups=mobile
```

Config defaults live in `src/test/resources/config.properties` and can be
overridden per run, e.g. `-Dweb.baseUrl=... -Dandroid.deviceName=...`.

## Reports

```bash
mvn test
allure serve target/allure-results
```

## CI

`.github/workflows/ci.yml` runs the web suite headlessly on every push/PR.
Mobile tests require a real device/emulator + Appium server, so they're left
for local or device-farm execution (`mvn test -Dgroups=mobile`).
