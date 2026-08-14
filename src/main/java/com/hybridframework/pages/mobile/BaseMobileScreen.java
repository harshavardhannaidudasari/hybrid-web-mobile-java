package com.hybridframework.pages.mobile;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import com.hybridframework.utils.Waits;

import java.time.Duration;

public abstract class BaseMobileScreen {

    protected final WebDriver driver;
    private static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(15);

    protected BaseMobileScreen(WebDriver driver) {
        this.driver = driver;
    }

    protected WebElement find(By locator) {
        return find(locator, DEFAULT_TIMEOUT);
    }

    protected WebElement find(By locator, Duration timeout) {
        return Waits.visible(driver, locator, timeout);
    }

    protected void click(By locator) {
        click(locator, DEFAULT_TIMEOUT);
    }

    protected void click(By locator, Duration timeout) {
        Waits.clickable(driver, locator, timeout).click();
    }

    protected void type(By locator, String text) {
        type(locator, text, DEFAULT_TIMEOUT);
    }

    protected void type(By locator, String text, Duration timeout) {
        WebElement el = find(locator, timeout);
        el.clear();
        el.sendKeys(text);
    }
}
