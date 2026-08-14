package com.hybridframework.core;

import com.hybridframework.config.ConfigManager;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Single entry point for both web and mobile drivers. Because AppiumDriver
 * implements Selenium's WebDriver interface, page objects and base test
 * classes only ever depend on WebDriver - the hybrid part of "hybrid
 * framework" lives entirely here.
 */
public final class DriverFactory {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverFactory() {
    }

    public static WebDriver getDriver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException("Driver not initialized - call createDriver() first");
        }
        return driver;
    }

    public static WebDriver createDriver(Platform platform) {
        WebDriver driver = switch (platform) {
            case WEB -> createWebDriver();
            case ANDROID -> createAndroidDriver();
            case IOS -> createIosDriver();
        };
        DRIVER.set(driver);
        return driver;
    }

    private static WebDriver createWebDriver() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        if (ConfigManager.getBoolean("web.headless", false)) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1400,1000");
        ChromeDriver driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        return driver;
    }

    private static WebDriver createAndroidDriver() {
        UiAutomator2Options options = new UiAutomator2Options()
                .setDeviceName(ConfigManager.get("android.deviceName"))
                .setAppPackage(ConfigManager.get("android.appPackage"))
                .setAppActivity(ConfigManager.get("android.appActivity"))
                .setNoReset(true)
                .setNewCommandTimeout(Duration.ofSeconds(
                        Long.parseLong(ConfigManager.get("mobile.newCommandTimeout", "120"))));
        AndroidDriver driver = new AndroidDriver(appiumUrl(), options);
        // appium:appPackage/appActivity alone don't reliably foreground a
        // pre-installed system app like Settings on every UiAutomator2
        // version - activate it explicitly so tests don't start on the
        // home screen.
        driver.executeScript("mobile: startActivity", Map.of(
                "intent", ConfigManager.get("android.appPackage") + "/" + ConfigManager.get("android.appActivity")));
        return driver;
    }

    /**
     * iOS runs on BrowserStack App Automate (a cloud real-device farm)
     * instead of a local Appium server, since there is no Mac/simulator on
     * this machine. Credentials/app id are never hardcoded - they're read
     * from the plain BROWSERSTACK_* env vars BrowserStack's own docs use,
     * falling back to config.properties / -D overrides. See README for the
     * one-time app upload step that produces BROWSERSTACK_APP_ID.
     */
    private static WebDriver createIosDriver() {
        String hubUrl = ConfigManager.getEnvOrConfig(
                "BROWSERSTACK_HUB_URL", "browserstack.hubUrl", "https://hub-cloud.browserstack.com/wd/hub");
        String username = ConfigManager.getEnvOrConfig("BROWSERSTACK_USERNAME", "browserstack.username", null);
        String accessKey = ConfigManager.getEnvOrConfig("BROWSERSTACK_ACCESS_KEY", "browserstack.accessKey", null);
        String appId = ConfigManager.getEnvOrConfig("BROWSERSTACK_APP_ID", "browserstack.appId", null);

        Map<String, Object> bstackOptions = new HashMap<>();
        bstackOptions.put("userName", username);
        bstackOptions.put("accessKey", accessKey);
        bstackOptions.put("projectName", "Hybrid Web+Mobile Java");
        bstackOptions.put("buildName", "iOS BrowserStack");
        bstackOptions.put("sessionName", "iOS Text Input Smoke Test");
        bstackOptions.put("debug", true);

        XCUITestOptions options = new XCUITestOptions()
                .setDeviceName(ConfigManager.get("ios.deviceName", "iPhone 14"))
                .setPlatformVersion(ConfigManager.get("ios.platformVersion", "16"))
                .setApp(appId)
                .setNewCommandTimeout(Duration.ofSeconds(
                        Long.parseLong(ConfigManager.get("mobile.newCommandTimeout", "120"))))
                .amend("bstack:options", bstackOptions);

        try {
            return new IOSDriver(new URL(hubUrl), options);
        } catch (MalformedURLException e) {
            throw new IllegalStateException("Invalid BrowserStack hub URL: " + hubUrl, e);
        }
    }

    private static URL appiumUrl() {
        try {
            return new URL(ConfigManager.get("mobile.appiumServerUrl"));
        } catch (MalformedURLException e) {
            throw new IllegalStateException("Invalid mobile.appiumServerUrl in config.properties", e);
        }
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            driver.quit();
            DRIVER.remove();
        }
    }
}
