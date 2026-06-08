package com.qaai.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/**
 * Page Object Model for the Login Page.
 * URL: https://practicetestautomation.com/practice-test-login/
 *
 * MODULE 3 — Page Object Model with Copilot
 * Ask Copilot: "Add a method to check if error banner is displayed"
 */
public class LoginPage {

    private final Page page;

    // ── Selectors ───────────────────────────────────────────────────────────
    private static final String URL =
        "https://practicetestautomation.com/practice-test-login/";
    private final Locator usernameInput;
    private final Locator passwordInput;
    private final Locator submitButton;
    private final Locator errorMessage;
    private final Locator successTitle;

    // ── Constructor ─────────────────────────────────────────────────────────
    public LoginPage(Page page) {
        this.page          = page;
        this.usernameInput = page.locator("#username");
        this.passwordInput = page.locator("#password");
        this.submitButton  = page.locator("#submit");
        this.errorMessage  = page.locator("#error");
        this.successTitle  = page.locator(".post-title");
    }

    // ── Actions ─────────────────────────────────────────────────────────────
    public void navigate() {
        page.navigate(URL);
    }

    public void login(String username, String password) {
        usernameInput.fill(username);
        passwordInput.fill(password);
        submitButton.click();
    }

    public void clickSubmit() {
        submitButton.click();
    }

    public void enterUsername(String username) {
        usernameInput.fill(username);
    }

    public void enterPassword(String password) {
        passwordInput.fill(password);
    }

    // ── Assertions / Getters ────────────────────────────────────────────────
    public String getErrorMessage() {
        return errorMessage.textContent().trim();
    }

    public boolean isErrorVisible() {
        return errorMessage.isVisible();
    }

    public boolean isLoginSuccessful() {
        return successTitle.isVisible()
            && successTitle.textContent().contains("Logged In Successfully");
    }

    public String getPageTitle() {
        return page.title();
    }

    public String getSuccessHeading() {
        return successTitle.textContent().trim();
    }
}
