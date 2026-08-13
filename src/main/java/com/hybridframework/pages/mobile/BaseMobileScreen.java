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
        return Waits.visible(driver, locator, DEFAULT_TIMEOUT);
    }

    protected void click(By locator) {
        Waits.clickable(driver, locator, DEFAULT_TIMEOUT).click();
    }

    protected void type(By locator, String text) {
        WebElement el = find(locator);
        el.clear();
        el.sendKeys(text);
    }
}
