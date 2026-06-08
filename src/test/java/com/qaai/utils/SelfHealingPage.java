package com.qaai.utils;

import com.microsoft.playwright.*;

/**
 * Smart page wrapper — self-heals broken selectors using Claude AI.
 *
 * When a selector fails, this asks Claude for alternatives,
 * tries them, and tells you which one worked so you can update the test.
 *
 * MODULE 7 — Self-Healing Tests
 *
 * COPILOT EXERCISE:
 *   Ask Copilot Chat: "Add a smartAssertText method that
 *   checks text content and self-heals if locator fails"
 */
public class SelfHealingPage {

    private final Page        page;
    private final ClaudeHelper claude;

    public SelfHealingPage(Page page) {
        this.page   = page;
        this.claude = new ClaudeHelper();
    }

    /**
     * Click element. If selector fails → asks Claude for alternatives.
     */
    public void smartClick(String selector, String description) {
        try {
            page.locator(selector).click(new Locator.ClickOptions().setTimeout(5_000));
            log("✅ Clicked: " + selector);
        } catch (Exception e) {
            log("⚠️  Selector failed: " + selector);
            heal(selector, description, "click");
        }
    }

    /**
     * Fill text field. Self-heals if selector not found.
     */
    public void smartFill(String selector, String value, String description) {
        try {
            page.locator(selector).fill(value);
            log("✅ Filled: " + selector);
        } catch (Exception e) {
            log("⚠️  Fill failed: " + selector);
            String html    = page.content().substring(0, Math.min(3000, page.content().length()));
            String alts    = claude.suggestAlternativeSelectors(selector, description, html);
            log("🤖 Claude suggests: " + alts);
            for (String alt : alts.split(",")) {
                alt = alt.trim();
                try {
                    page.locator(alt).fill(value);
                    log("✅ Self-healed fill using: " + alt + "  ← update your selector!");
                    return;
                } catch (Exception ignored) { }
            }
            throw new RuntimeException("Could not fill '" + description + "' with any selector.");
        }
    }

    /**
     * Get text content. Falls back to page title if locator fails.
     */
    public String smartGetText(String selector, String description) {
        try {
            return page.locator(selector).textContent();
        } catch (Exception e) {
            log("⚠️  GetText failed for: " + selector + " — returning page title as fallback");
            return page.title();
        }
    }

    // ── Private helpers ──────────────────────────────────────────────────────

    private void heal(String brokenSelector, String description, String action) {
        String html = page.content().substring(0, Math.min(3000, page.content().length()));
        String alts = claude.suggestAlternativeSelectors(brokenSelector, description, html);
        log("🤖 Claude suggests: " + alts);

        for (String alt : alts.split(",")) {
            alt = alt.trim();
            try {
                if ("click".equals(action)) {
                    page.locator(alt).click(new Locator.ClickOptions().setTimeout(3_000));
                }
                log("✅ Self-healed using: " + alt + "  ← update your selector!");
                return;
            } catch (Exception ignored) {
                log("❌ Also failed: " + alt);
            }
        }
        throw new RuntimeException("Could not " + action + " '" + description + "'.");
    }

    private void log(String msg) {
        System.out.println("[SelfHealing] " + msg);
    }
}
