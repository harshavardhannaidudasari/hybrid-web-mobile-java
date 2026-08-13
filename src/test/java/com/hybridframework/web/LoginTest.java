package com.hybridframework.web;

import com.hybridframework.base.BaseTest;
import com.hybridframework.config.ConfigManager;
import com.hybridframework.pages.web.InventoryPage;
import com.hybridframework.pages.web.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {

    @Test(groups = "web", description = "Valid credentials land the user on the inventory page")
    public void standardUserCanLogIn() {
        driver.get(ConfigManager.get("web.baseUrl"));
        InventoryPage inventory = new LoginPage(driver).loginAs("standard_user", "secret_sauce");

        Assert.assertEquals(inventory.getPageTitle(), "Products");
        Assert.assertTrue(inventory.getItemCount() > 0, "Expected at least one product to be listed");
    }

    @Test(groups = "web", description = "Locked-out user sees an error instead of the inventory page")
    public void lockedOutUserSeesError() {
        driver.get(ConfigManager.get("web.baseUrl"));
        LoginPage loginPage = new LoginPage(driver);
        loginPage.submitLogin("locked_out_user", "secret_sauce");

        Assert.assertTrue(loginPage.getErrorMessage().contains("locked out"));
    }
}
