package com.hybridframework.pages.mobile;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;

/** Android Settings app search screen - no custom APK required to run this sample. */
public class SettingsScreen extends BaseMobileScreen {

    private final By searchIcon = By.id("com.android.settings:id/search_action_bar");
    // Tapping the search bar hands off to the separate Settings Suggestions
    // (search) app, whose edit text lives under its own package id.
    private final By searchBox = By.id("com.google.android.settings.intelligence:id/open_search_view_edit_text");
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
