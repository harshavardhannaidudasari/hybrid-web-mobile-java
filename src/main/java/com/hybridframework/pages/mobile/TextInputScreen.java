package com.hybridframework.pages.mobile;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.time.Duration;

/**
 * BrowserStack's official iOS sample app ("BStackSampleApp") home screen.
 * Tapping "Text Button" reveals a text field; submitting it echoes the typed
 * value back in "Text Output". This is BrowserStack's own reference flow for
 * App Automate smoke tests (ios/examples/run-first-test/specs/first_test.js
 * in their sample repo), addressed by accessibility id exactly as their
 * sample does, so no custom APK/IPA is required beyond the public sample app
 * (see README for the one-time upload step).
 */
public class TextInputScreen extends BaseMobileScreen {

    // BrowserStack's own sample waits up to 30s per element on real devices
    // (queueing/provisioning can be slow) - matched here rather than this
    // screen inheriting BaseMobileScreen's shorter local-emulator default.
    private static final Duration TIMEOUT = Duration.ofSeconds(30);

    private final By textButton = AppiumBy.accessibilityId("Text Button");
    private final By textInput = AppiumBy.accessibilityId("Text Input");
    private final By textOutput = AppiumBy.accessibilityId("Text Output");

    public TextInputScreen(WebDriver driver) {
        super(driver);
    }

    public TextInputScreen tapTextButton() {
        click(textButton, TIMEOUT);
        return this;
    }

    public TextInputScreen submitText(String value) {
        type(textInput, value + "\n", TIMEOUT);
        return this;
    }

    public String getOutputText() {
        return find(textOutput, TIMEOUT).getText();
    }
}
