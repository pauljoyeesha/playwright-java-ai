package com.qaai.utils;

import com.google.gson.*;
import okhttp3.*;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Claude AI helper — calls Anthropic API from Java tests.
 *
 * SETUP:
 *   1. Get a free API key: https://console.anthropic.com/
 *   2. Set env variable:
 *      Mac/Linux: export ANTHROPIC_API_KEY=sk-ant-xxxx
 *      Windows:   set ANTHROPIC_API_KEY=sk-ant-xxxx
 *
 * MODULE 6 — Claude AI Integration
 */
public class ClaudeHelper {

    private static final String API_URL   = "https://api.anthropic.com/v1/messages";
    private static final String MODEL     = "claude-3-haiku-20240307";
    private static final int    MAX_TOKENS = 2048;

    private final OkHttpClient httpClient = new OkHttpClient();
    private final Gson         gson       = new Gson();
    private final String       apiKey;

    public ClaudeHelper() {
        this.apiKey = System.getenv("ANTHROPIC_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            System.out.println("╔══════════════════════════════════════════════════╗");
            System.out.println("║  ANTHROPIC_API_KEY not set — using mock output   ║");
            System.out.println("║  Get free key: https://console.anthropic.com/    ║");
            System.out.println("║  Then: export ANTHROPIC_API_KEY=sk-ant-xxxx      ║");
            System.out.println("╚══════════════════════════════════════════════════╝");
        }
    }

    // ── Core ask method ──────────────────────────────────────────────────────

    public String ask(String prompt) {
        if (apiKey == null || apiKey.isBlank()) {
            return mockResponse(prompt);
        }

        String body = gson.toJson(Map.of(
            "model",      MODEL,
            "max_tokens", MAX_TOKENS,
            "messages",   List.of(Map.of("role", "user", "content", prompt))
        ));

        Request request = new Request.Builder()
            .url(API_URL)
            .post(RequestBody.create(body, MediaType.parse("application/json")))
            .addHeader("x-api-key",           apiKey)
            .addHeader("anthropic-version",   "2023-06-01")
            .addHeader("content-type",        "application/json")
            .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                return "API Error " + response.code() + ": " + response.message();
            }
            JsonObject json = gson.fromJson(response.body().string(), JsonObject.class);
            return json.getAsJsonArray("content")
                       .get(0).getAsJsonObject()
                       .get("text").getAsString();
        } catch (IOException e) {
            return "Network error: " + e.getMessage();
        }
    }

    // ── Convenience methods ──────────────────────────────────────────────────

    /** Generate test cases from a feature/ticket description. */
    public String generateTestCases(String featureDescription) {
        return ask("""
            You are a senior QA engineer.

            Feature:
            %s

            Generate 10 test cases as a markdown table:
            | Test ID | Scenario | Input | Expected Result | Priority |

            Cover: happy path, negative, boundary, security.
            """.formatted(featureDescription));
    }

    /** Diagnose a failing Playwright test. */
    public String diagnoseFailure(String testCode, String errorOutput) {
        return ask("""
            A Playwright Java test is failing. Diagnose and fix it.

            Test code:
            %s

            Error:
            %s

            Respond with:
            1. Root cause (1 sentence, plain English)
            2. Fixed code snippet
            3. Prevention tip
            """.formatted(testCode, errorOutput));
    }

    /** Generate structured test data as a JSON array. */
    public String generateTestData(String formDescription) {
        return ask("""
            Generate test data for this form:
            %s

            Return ONLY a JSON array. Each item:
            {
              "scenario": "what this tests",
              "isValid": true/false,
              "data": { all field values }
            }
            Include: 3 valid, 4 invalid, 3 boundary rows.
            """.formatted(formDescription));
    }

    /** Ask Claude to suggest alternative selectors when one breaks. */
    public String suggestAlternativeSelectors(String brokenSelector,
                                               String elementDescription,
                                               String htmlSnippet) {
        return ask("""
            A Playwright locator is broken: "%s"
            Element description: "%s"

            Page HTML snippet:
            %s

            Suggest 3 CSS selectors to find this element.
            Return ONLY a comma-separated list. No explanation.
            """.formatted(brokenSelector, elementDescription, htmlSnippet));
    }

    /** Generate a full Playwright Java test class from a ticket. */
    public String generateTestClass(String ticket, String className) {
        return ask("""
            Write a complete Playwright Java + TestNG test class.

            Ticket:
            %s

            Rules:
            - Class name: %s
            - Package: com.qaai.generated
            - Use TestNG @Test, @BeforeClass, @AfterClass, @BeforeMethod, @AfterMethod
            - Use PlaywrightAssertions.assertThat()
            - Descriptive test names
            - TODO comments where real selectors are needed

            Output ONLY Java code starting with: package com.qaai.generated;
            """.formatted(ticket, className));
    }

    // ── Mock fallback ────────────────────────────────────────────────────────

    private String mockResponse(String prompt) {
        if (prompt.contains("test cases") || prompt.contains("Feature")) {
            return """
                ⚠️  MOCK OUTPUT — set ANTHROPIC_API_KEY for real AI results

                | Test ID | Scenario | Input | Expected Result | Priority |
                |---------|----------|-------|-----------------|----------|
                | TC001 | Valid login | user=student, pass=Password123 | Dashboard shown | High |
                | TC002 | Wrong password | user=student, pass=wrong | Error message | High |
                | TC003 | Empty username | user=, pass=Password123 | Validation error | High |
                | TC004 | Empty both fields | user=, pass= | Validation error | High |
                | TC005 | SQL injection | user=' OR 1=1--, pass=any | Error, no crash | High |
                | TC006 | Very long username (200 chars) | user=aaa..., pass=Password123 | Handled gracefully | Med |
                | TC007 | Username with spaces | user= student , pass=Password123 | Error or trimmed | Med |
                | TC008 | Correct case sensitive password | user=student, pass=password123 | Error shown | High |
                | TC009 | Max length valid password | 50 char valid password | Login succeeds | Med |
                | TC010 | Special chars in password | pass=P@$$w0rd!23 | Login succeeds | Med |
                """;
        }
        if (prompt.contains("failing") || prompt.contains("error") || prompt.contains("diagnose")) {
            return """
                ⚠️  MOCK DIAGNOSIS — set ANTHROPIC_API_KEY for real AI diagnosis

                Root cause: The locator '#error-message' does not match any element on the page.

                Fix:
                // Change this:
                page.locator("#error-message")
                // To one of these (inspect your page to confirm):
                page.locator("#error")
                page.locator(".error-msg")
                page.getByRole(AriaRole.ALERT)

                Prevention: Use data-testid attributes in HTML for stable test selectors.
                  <div data-testid="login-error">...</div>
                  Then: page.locator("[data-testid='login-error']")
                """;
        }
        return "⚠️  MOCK — Set ANTHROPIC_API_KEY to get real Claude responses.\n"
             + "Get your free key at: https://console.anthropic.com/";
    }
}
