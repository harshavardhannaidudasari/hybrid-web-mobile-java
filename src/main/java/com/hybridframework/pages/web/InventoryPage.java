package com.hybridframework.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;

/** saucedemo.com product listing page, shown after a successful login. */
public class InventoryPage extends BaseWebPage {

    private final By pageTitle = By.className("title");
    private final By inventoryItems = By.className("inventory_item");

    public InventoryPage(WebDriver driver) {
        super(driver);
    }

    public String getPageTitle() {
        return find(pageTitle).getText();
    }

    public int getItemCount() {
        List<org.openqa.selenium.WebElement> items = driver.findElements(inventoryItems);
        return items.size();
    }
}
