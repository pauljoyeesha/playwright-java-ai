package com.qaai.tests;

import com.microsoft.playwright.*;
import com.qaai.utils.BrowserManager;
import org.testng.annotations.*;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * MODULE 2 — Your First Playwright Java Test
 *
 * Practice site: https://practicetestautomation.com/practice-test-login/
 * Valid login:   username=student  password=Password123
 *
 * Run:  mvn test -Dtest=LoginTest
 * View: mvn test -Dtest=LoginTest -Dheadless=false
 *
 * COPILOT EXERCISE:
 *   1. Place cursor inside an empty @Test method
 *   2. Press Ctrl+I and type: "add assertions to verify error text"
 *   3. Accept Copilot's suggestion with Tab
 */
public class LoginTest extends BrowserManager {

    private static final String URL = "https://practicetestautomation.com/practice-test-login/";

    @BeforeClass
    public static void setup() {
        launchBrowser();
    }

    @AfterClass
    public static void teardown() {
        closeBrowser();
    }

    @BeforeMethod
    public void openPage() {
        newPage();
        page.navigate(URL);
    }

    @AfterMethod
    public void close() {
        closePage();
    }

    // ── Tests ────────────────────────────────────────────────────────────────

    @Test(description = "Valid credentials → success page shown")
    public void testValidLogin() {
        page.fill("#username", "student");
        page.fill("#password", "Password123");
        page.click("#submit");

        assertThat(page.locator(".post-title"))
            .containsText("Logged In Successfully");
    }

    @Test(description = "Wrong password → error message displayed")
    public void testWrongPassword() {
        page.fill("#username", "student");
        page.fill("#password", "wrongpassword");
        page.click("#submit");

        assertThat(page.locator("#error"))
            .isVisible();
        assertThat(page.locator("#error"))
            .containsText("Your password is invalid!");
    }

    @Test(description = "Wrong username → error message displayed")
    public void testWrongUsername() {
        page.fill("#username", "wronguser");
        page.fill("#password", "Password123");
        page.click("#submit");

        assertThat(page.locator("#error"))
            .containsText("Your username is invalid!");
    }

    @Test(description = "Empty username → error shown")
    public void testEmptyUsername() {
        page.fill("#password", "Password123");
        page.click("#submit");

        assertThat(page.locator("#error")).isVisible();
    }

    @Test(description = "Empty password → error shown")
    public void testEmptyPassword() {
        page.fill("#username", "student");
        page.click("#submit");

        assertThat(page.locator("#error")).isVisible();
    }

    @Test(description = "Both fields empty → error shown")
    public void testBothFieldsEmpty() {
        page.click("#submit");

        assertThat(page.locator("#error")).isVisible();
    }
}
