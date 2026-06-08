package com.qaai.tests;

import com.qaai.pages.LoginPage;
import com.qaai.utils.BrowserManager;
import org.testng.annotations.*;

import static org.testng.Assert.*;

/**
 * MODULE 3 — Page Object Model Tests
 *
 * Same tests as LoginTest, but using LoginPage POM.
 * Notice how clean the test methods are — no raw selectors.
 *
 * Run: mvn test -Dtest=LoginPOMTest
 *
 * COPILOT EXERCISE:
 *   Open LoginPage.java, add a new method, then use it here.
 *   Ask Copilot Chat: "Add a method to check if the username field has focus"
 */
public class LoginPOMTest extends BrowserManager {

    private LoginPage loginPage;

    @BeforeClass
    public static void setup() {
        launchBrowser();
    }

    @AfterClass
    public static void teardown() {
        closeBrowser();
    }

    @BeforeMethod
    public void init() {
        newPage();
        loginPage = new LoginPage(page);
        loginPage.navigate();
    }

    @AfterMethod
    public void close() {
        closePage();
    }

    // ── Tests ────────────────────────────────────────────────────────────────

    @Test(description = "Valid login succeeds")
    public void testValidLogin() {
        loginPage.login("student", "Password123");
        assertTrue(loginPage.isLoginSuccessful(),
            "Expected success heading after valid login");
    }

    @Test(description = "Wrong password shows error")
    public void testWrongPassword() {
        loginPage.login("student", "wrongpass");
        assertTrue(loginPage.isErrorVisible(), "Error should be visible");
        assertTrue(loginPage.getErrorMessage().contains("invalid"),
            "Error should mention 'invalid'");
    }

    @Test(description = "Empty fields show error")
    public void testEmptyFields() {
        loginPage.clickSubmit();
        assertTrue(loginPage.isErrorVisible(), "Validation error should appear");
    }
}
