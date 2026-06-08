package com.qaai.tests;

import com.qaai.utils.ClaudeHelper;
import org.testng.annotations.*;

import static org.testng.Assert.*;

/**
 * MODULE 6 — Claude AI Integration Tests
 *
 * Demonstrates calling Claude from inside your test code:
 *  - Generate test cases on demand
 *  - Diagnose failures automatically
 *  - Create structured test data
 *
 * Run: mvn test -Dtest=AITestGeneratorTest
 *
 * SETUP (for real AI output):
 *   export ANTHROPIC_API_KEY=sk-ant-xxxx
 *   (without the key, mock output is returned so tests still pass)
 *
 * COPILOT EXERCISE:
 *   Ask Copilot Chat: "Add a test that asks Claude to review
 *   the LoginTest.java file and suggest improvements"
 */
public class AITestGeneratorTest {

    private ClaudeHelper claude;

    @BeforeClass
    public void setup() {
        claude = new ClaudeHelper();
    }

    // ── Test 1: Generate test cases from a feature description ───────────────

    @Test(description = "Claude generates test cases for password reset feature")
    public void testGenerateTestCases() {
        String feature = """
            Password Reset Flow:
            - User enters email on /forgot-password → receives reset link
            - Reset link expires after 30 minutes
            - New password: min 8 chars, 1 uppercase, 1 number, 1 special char
            - Cannot reuse last 3 passwords
            - After reset, all other sessions are logged out
            """;

        String result = claude.generateTestCases(feature);

        System.out.println("\n📋 CLAUDE GENERATED TEST CASES:");
        System.out.println("─".repeat(60));
        System.out.println(result);
        System.out.println("─".repeat(60));

        assertNotNull(result, "Claude should return test cases");
        assertFalse(result.isBlank(), "Response should not be blank");
        // In production: parse markdown table → create @Test methods dynamically
    }

    // ── Test 2: Diagnose a test failure ──────────────────────────────────────

    @Test(description = "Claude diagnoses a failing Playwright test")
    public void testDiagnoseFailure() {
        String failingTest = """
            @Test
            public void testLoginError() {
                page.fill("#username", "baduser");
                page.fill("#password", "badpass");
                page.click("#submit");
                assertThat(page.locator("#error-message"))
                    .containsText("Invalid credentials");
            }
            """;

        String errorOutput = """
            com.microsoft.playwright.TimeoutError:
            page.locator("#error-message")
            Error: Locator not found within 30000ms
            at LoginTest.testLoginError(LoginTest.java:42)
            """;

        String diagnosis = claude.diagnoseFailure(failingTest, errorOutput);

        System.out.println("\n🔍 CLAUDE DIAGNOSIS:");
        System.out.println("─".repeat(60));
        System.out.println(diagnosis);
        System.out.println("─".repeat(60));

        assertNotNull(diagnosis, "Claude should provide a diagnosis");
        assertFalse(diagnosis.isBlank());
    }

    // ── Test 3: Generate structured test data ────────────────────────────────

    @Test(description = "Claude generates test data JSON for registration form")
    public void testGenerateTestData() {
        String form = """
            User Registration Form:
            - Full name: required, 2–50 characters
            - Email: required, valid email format
            - Password: required, 8+ chars, 1 uppercase, 1 number, 1 special char
            - Date of birth: must be 18+
            - Phone: optional, format 10 digits
            """;

        String data = claude.generateTestData(form);

        System.out.println("\n📊 CLAUDE TEST DATA:");
        System.out.println("─".repeat(60));
        System.out.println(data);
        System.out.println("─".repeat(60));

        assertNotNull(data);
        assertFalse(data.isBlank());
    }

    // ── Test 4: Generate a full test class ───────────────────────────────────

    @Test(description = "Claude generates a Playwright Java test class from ticket")
    public void testGenerateTestClass() {
        String ticket = """
            TICKET: SHOP-301
            Feature: Product Search

            - Search bar visible in header on every page
            - Typing 3+ characters shows autocomplete suggestions
            - Pressing Enter navigates to /search?q=<term>
            - Empty search shows: "Please enter a search term"
            - No results shows: "No results found for '<term>'"
            - Results count shown: "Showing X results for '<term>'"
            """;

        String javaClass = claude.generateTestClass(ticket, "SearchTest");

        System.out.println("\n☕ CLAUDE GENERATED JAVA CLASS (first 600 chars):");
        System.out.println("─".repeat(60));
        System.out.println(javaClass.substring(0, Math.min(600, javaClass.length())));
        System.out.println("...");
        System.out.println("─".repeat(60));
        System.out.println("Full class length: " + javaClass.length() + " chars");

        assertNotNull(javaClass);
        assertTrue(javaClass.length() > 100, "Generated class should have real content");
    }
}
