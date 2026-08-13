package com.hybridframework.mobile;

import com.hybridframework.base.BaseTest;
import com.hybridframework.pages.mobile.SettingsScreen;
import org.testng.Assert;
import org.testng.annotations.Test;

public class SettingsSearchTest extends BaseTest {

    @Test(groups = "mobile", description = "Searching settings for 'Wi-Fi' returns at least one result")
    public void searchingReturnsResults() {
        SettingsScreen settings = new SettingsScreen(driver);
        settings.openSearch().searchFor("Wi-Fi");

        Assert.assertFalse(settings.getResults().isEmpty(), "Expected at least one search result");
    }
}
