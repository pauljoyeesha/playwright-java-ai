package com.qaai.utils;

import com.microsoft.playwright.*;

/**
 * Centralized browser lifecycle manager.
 * All test classes extend or use this to avoid duplicate setup code.
 *
 * Usage — extend in your test class:
 *   public class MyTest extends BrowserManager { ... }
 */
public class BrowserManager {

    protected static Playwright playwright;
    protected static Browser     browser;
    protected        BrowserContext context;
    protected        Page            page;

    public static void launchBrowser(boolean headless) {
        playwright = Playwright.create();
        browser    = playwright.chromium().launch(
            new BrowserType.LaunchOptions()
                .setHeadless(headless)
                .setSlowMo(headless ? 0 : 100)   // slow-mo only in headed mode
        );
    }

    public static void launchBrowser() {
        // Default: read system property -Dheadless=false, else true
        boolean headless = !System.getProperty("headless", "true")
                                   .equalsIgnoreCase("false");
        launchBrowser(headless);
    }

    public static void closeBrowser() {
        if (playwright != null) playwright.close();
    }

    public void newPage() {
        context = browser.newContext();
        page    = context.newPage();
    }

    public void closePage() {
        if (context != null) context.close();
    }
}
