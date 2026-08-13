package com.hybridframework.base;

import com.hybridframework.core.DriverFactory;
import com.hybridframework.core.Platform;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Parameters;

public abstract class BaseTest {

    protected WebDriver driver;

    @BeforeMethod(alwaysRun = true)
    @Parameters("platform")
    public void setUp(String platform) {
        driver = DriverFactory.createDriver(Platform.valueOf(platform.toUpperCase()));
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverFactory.quitDriver();
    }
}
