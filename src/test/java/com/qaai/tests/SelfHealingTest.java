package com.qaai.tests;

import com.qaai.utils.BrowserManager;
import com.qaai.utils.SelfHealingPage;
import org.testng.annotations.*;

/**
 * MODULE 7 — Self-Healing Tests Demo
 *
 * Shows how SelfHealingPage handles broken selectors gracefully
 * by asking Claude to find alternative selectors automatically.
 *
 * Run: mvn test -Dtest=SelfHealingTest -Dheadless=false
 *      (headed mode so you can watch the self-healing in action)
 *
 * COPILOT EXERCISE:
 *   Ask Copilot Chat: "Add a test that intentionally uses wrong selectors
 *   and assert that self-healing kicks in"
 */
public class SelfHealingTest extends BrowserManager {

    private static final String URL = "https://practicetestautomation.com/practice-test-login/";

    @BeforeClass
    public static void setup() {
        launchBrowser(false); // headed so you can see it work
    }

    @AfterClass
    public static void teardown() {
        closeBrowser();
    }

    @BeforeMethod
    public void init() {
        newPage();
        page.navigate(URL);
    }

    @AfterMethod
    public void close() {
        closePage();
    }

    @Test(description = "Login using SelfHealingPage wrapper")
    public void testLoginWithSelfHealing() {
        SelfHealingPage smartPage = new SelfHealingPage(page);

        // These selectors are correct — work normally
        smartPage.smartFill("#username",   "student",     "username field");
        smartPage.smartFill("#password",   "Password123", "password field");
        smartPage.smartClick("#submit",                   "login button");

        // Get success heading
        String heading = smartPage.smartGetText(".post-title", "success heading");
        System.out.println("\n✅ Page heading: " + heading);

        org.testng.Assert.assertTrue(
            heading.contains("Logged In"),
            "Expected 'Logged In' in heading, got: " + heading
        );
    }

    @Test(description = "Self-healing demo: wrong selector triggers Claude fallback")
    public void testSelfHealingWithBrokenSelector() {
        SelfHealingPage smartPage = new SelfHealingPage(page);

        // Intentionally wrong selectors — Claude will find the real ones
        // (without API key, a RuntimeException will be thrown — that's expected)
        System.out.println("\n⚠️  Using intentionally broken selector to trigger self-healing...");
        System.out.println("   (Set ANTHROPIC_API_KEY to see Claude suggest real selectors)");

        try {
            smartPage.smartFill("#user-field", "student", "username input");
            smartPage.smartFill("#pass-field", "Password123", "password input");
            smartPage.smartClick("#login-btn", "submit button");
        } catch (RuntimeException e) {
            System.out.println("Expected failure without API key: " + e.getMessage());
            System.out.println("Set ANTHROPIC_API_KEY and run again to see self-healing!");
        }
    }
}
