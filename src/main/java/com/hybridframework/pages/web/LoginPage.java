package com.hybridframework.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** saucedemo.com login page. */
public class LoginPage extends BaseWebPage {

    private final By username = By.id("user-name");
    private final By password = By.id("password");
    private final By loginButton = By.id("login-button");
    private final By errorMessage = By.cssSelector("[data-test='error']");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public InventoryPage loginAs(String user, String pass) {
        submitLogin(user, pass);
        return new InventoryPage(driver);
    }

    public void submitLogin(String user, String pass) {
        type(username, user);
        type(password, pass);
        click(loginButton);
    }

    public String getErrorMessage() {
        return find(errorMessage).getText();
    }
}
