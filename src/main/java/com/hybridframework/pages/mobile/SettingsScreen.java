package com.hybridframework.pages.mobile;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;

/** Android Settings app search screen - no custom APK required to run this sample. */
public class SettingsScreen extends BaseMobileScreen {

    private final By searchIcon = By.xpath("//*[@content-desc='Search settings' or @text='Search settings']");
    private final By searchBox = By.id("android:id/search_src_text");
    private final By resultTitles = By.id("android:id/title");

    public SettingsScreen(WebDriver driver) {
        super(driver);
    }

    public SettingsScreen openSearch() {
        click(searchIcon);
        return this;
    }

    public SettingsScreen searchFor(String query) {
        type(searchBox, query);
        return this;
    }

    public List<org.openqa.selenium.WebElement> getResults() {
        return driver.findElements(resultTitles);
    }
}
