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

    private static WebDriver createIosDriver() {
        XCUITestOptions options = new XCUITestOptions()
                .setDeviceName(ConfigManager.get("ios.deviceName"))
                .setPlatformVersion(ConfigManager.get("ios.platformVersion"))
                .setBundleId(ConfigManager.get("ios.bundleId"))
                .setNoReset(true)
                .setNewCommandTimeout(Duration.ofSeconds(
                        Long.parseLong(ConfigManager.get("mobile.newCommandTimeout", "120"))));
        return new IOSDriver(appiumUrl(), options);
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
