package com.hybridframework.mobile;

import com.hybridframework.base.BaseTest;
import com.hybridframework.pages.mobile.TextInputScreen;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * iOS smoke test run against BrowserStack App Automate (a cloud real-device
 * farm) rather than a local simulator - see README "iOS (BrowserStack App
 * Automate)" section for the required env vars. Targets BrowserStack's own
 * public sample app, BStackSampleApp, so no custom IPA needs to be built.
 */
public class TextInputEchoTest extends BaseTest {

    @Test(groups = "mobile", description = "Submitting text in BStackSampleApp echoes it back in Text Output")
    public void submittedTextIsEchoedBack() {
        TextInputScreen screen = new TextInputScreen(driver);
        screen.tapTextButton();
        screen.submitText("hello@browserstack.com");

        Assert.assertEquals(screen.getOutputText(), "hello@browserstack.com",
                "Expected Text Output to echo back the submitted text");
    }
}
