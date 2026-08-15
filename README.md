# Hybrid Web + Mobile Automation Framework (Java)

[![CI](https://github.com/harshavardhannaidudasari/hybrid-web-mobile-java/actions/workflows/ci.yml/badge.svg)](https://github.com/harshavardhannaidudasari/hybrid-web-mobile-java/actions/workflows/ci.yml)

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
  pages/mobile/  BaseMobileScreen, SettingsScreen, TextInputScreen
  utils/         Waits
src/test/java/com/hybridframework/
  base/          BaseTest             # creates/quits the right driver per @Parameter
  web/           LoginTest            # saucedemo.com
  mobile/        SettingsSearchTest   # Android Settings app (no APK needed)
  mobile/        TextInputEchoTest    # iOS, via BrowserStack App Automate
```

## Prerequisites

- JDK 17+, Maven 3.9+
- Chrome (for web tests)
- For Android mobile tests: Appium server (`npm i -g appium && appium`), an
  Android emulator or device with the Settings app, and `UiAutomator2` driver
  installed (`appium driver install uiautomator2`)
- For iOS mobile tests: a [BrowserStack](https://www.browserstack.com/)
  account - see "iOS (BrowserStack App Automate)" below. No Mac, Xcode, or
  simulator needed; the test runs on a real device in BrowserStack's cloud.

## Running tests

```bash
# Everything (web + mobile, per testng.xml)
mvn test

# Web only, headless
mvn test -Dgroups=web -Dweb.headless=true

# Mobile only - Android local emulator + iOS on BrowserStack (see below for
# both sets of prerequisites/env vars)
mvn test -Dgroups=mobile

# Android mobile only (requires Appium server running on 127.0.0.1:4723)
mvn test -Dtest=SettingsSearchTest

# iOS mobile only (requires BrowserStack env vars, see below)
mvn test -Dtest=TextInputEchoTest
```

Config defaults live in `src/test/resources/config.properties` and can be
overridden per run, e.g. `-Dweb.baseUrl=... -Dandroid.deviceName=...`.

## iOS (BrowserStack App Automate)

Local iOS simulation isn't possible on this (Windows) machine, so the iOS
test runs on a real device in [BrowserStack App
Automate](https://www.browserstack.com/app-automate) instead of a local
Appium server. It exercises BrowserStack's own public demo app,
**BStackSampleApp**: tap "Text Button", type an email into "Text Input",
submit it, and assert "Text Output" echoes it back.

### 1. One-time setup: upload the sample app

BrowserStack requires the app to be uploaded to their storage once; this
returns an app id (`bs://...`) that's reused on every run, so it does **not**
need to be repeated per test run:

```bash
curl -u "$BROWSERSTACK_USERNAME:$BROWSERSTACK_ACCESS_KEY" -X POST "https://api-cloud.browserstack.com/app-automate/upload" \
  -F "url=https://www.browserstack.com/app-automate/sample-apps/ios/BStackSampleApp.ipa"
```

This returns `{"app_url":"bs://<hash>"}` - the `bs://<hash>` value is your
`BROWSERSTACK_APP_ID`.

### 2. Required environment variables

| Variable                  | Required | Description                                                        |
|----------------------------|----------|----------------------------------------------------------------------|
| `BROWSERSTACK_USERNAME`    | yes      | BrowserStack account username                                      |
| `BROWSERSTACK_ACCESS_KEY`  | yes      | BrowserStack account access key                                    |
| `BROWSERSTACK_APP_ID`      | yes      | `bs://...` value returned by the upload step above                 |
| `BROWSERSTACK_HUB_URL`     | no       | Appium hub URL (default `https://hub-cloud.browserstack.com/wd/hub`) |
| `BROWSERSTACK_DEVICE`      | no       | Not read directly - override via `-Dios.deviceName=...` (default `iPhone 14`) |
| `BROWSERSTACK_PLATFORM_VERSION` | no  | Not read directly - override via `-Dios.platformVersion=...` (default `17`) |

These are read directly via `System.getenv()` (matching BrowserStack's own
docs/samples), with `browserstack.*` keys in `config.properties` / `-D`
overrides as a fallback. Credentials are never hardcoded anywhere in this
repo.

### 3. Run just the iOS test

```bash
mvn test -Dtest=TextInputEchoTest
```

(Requires the three `BROWSERSTACK_*` env vars above to be exported first.)

## Reports

```bash
mvn test
allure serve target/allure-results
```

## CI

`.github/workflows/ci.yml` runs the web suite headlessly on every push/PR.
Mobile tests require a real device/emulator + Appium server, so they're left
for local or device-farm execution (`mvn test -Dgroups=mobile`).
