package com.qaai.utils;

import java.io.*;
import java.nio.file.*;

/**
 * MODULE 8 — Full Agentic Pipeline
 *
 * Ticket → Claude generates Java test class → save → instructions to run
 *
 * Usage:
 *   mvn exec:java -Dexec.mainClass=com.qaai.utils.TestPipeline -Dexec.classpathScope=test
 *
 * Change TICKET below to any feature/story from your work.
 */
public class TestPipeline {

    private final ClaudeHelper claude = new ClaudeHelper();

    private static final String OUTPUT_DIR =
        "src/test/java/com/qaai/generated/";

    // ── Change this to YOUR ticket ───────────────────────────────────────────
    private static final String TICKET = """
        TICKET: SHOP-301
        Feature: Product Search

        Acceptance Criteria:
        - Search bar visible in header on every page
        - Typing 3+ characters shows dropdown autocomplete suggestions
        - Pressing Enter or clicking Search → navigates to /search?q=<term>
        - Empty search submit shows inline error: "Please enter a search term"
        - Spaces-only search shows same error
        - Results page heading: "Showing X results for '<term>'"
        - No results: "No results found for '<term>'"
        - Search is case-insensitive (Java = java = JAVA)
        - Search term preserved in URL and input field after navigation
        """;

    private static final String CLASS_NAME = "SearchTest";

    // ── Pipeline steps ───────────────────────────────────────────────────────

    public String step1_generateTests() {
        System.out.println("\n🧠 Step 1: Claude generating Playwright Java tests...");
        String code = claude.generateTestClass(TICKET, CLASS_NAME);
        System.out.println("   Generated " + code.length() + " characters of Java code.");
        return code;
    }

    public void step2_saveFile(String code) throws IOException {
        System.out.println("💾 Step 2: Saving generated test class...");

        // Strip markdown fences if AI wrapped in ```java ... ```
        if (code.contains("```java")) {
            code = code.split("```java")[1].split("```")[0].strip();
        } else if (code.contains("```")) {
            code = code.split("```")[1].split("```")[0].strip();
        }

        Files.createDirectories(Paths.get(OUTPUT_DIR));
        String path = OUTPUT_DIR + CLASS_NAME + ".java";
        Files.writeString(Paths.get(path), code);
        System.out.println("   Saved → " + path);
    }

    public void step3_showInstructions() {
        System.out.println("\n▶️  Step 3: Run the generated test:");
        System.out.println("   mvn test -Dtest=" + CLASS_NAME);
        System.out.println("   mvn test -Dtest=" + CLASS_NAME + " -Dheadless=false   (with browser)");
        System.out.println();
        System.out.println("🔧 If tests fail, paste the error to Claude:");
        System.out.println("   ClaudeHelper claude = new ClaudeHelper();");
        System.out.println("   String fix = claude.diagnoseFailure(testCode, errorText);");
        System.out.println("   System.out.println(fix);");
    }

    // ── Main ─────────────────────────────────────────────────────────────────

    public static void main(String[] args) throws Exception {
        System.out.println("╔══════════════════════════════════════════════════╗");
        System.out.println("║     Agentic QA Pipeline: Ticket → Tests          ║");
        System.out.println("╚══════════════════════════════════════════════════╝");

        TestPipeline pipeline = new TestPipeline();

        String code = pipeline.step1_generateTests();

        // Preview first 500 chars
        System.out.println("\n📄 Preview:");
        System.out.println("─".repeat(50));
        System.out.println(code.substring(0, Math.min(500, code.length())) + "\n...");
        System.out.println("─".repeat(50));

        pipeline.step2_saveFile(code);
        pipeline.step3_showInstructions();

        System.out.println("\n✅ Pipeline complete!");
    }
}
