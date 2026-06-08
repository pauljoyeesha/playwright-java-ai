package com.qaai.tests;

import com.google.gson.*;
import com.microsoft.playwright.*;
import com.microsoft.playwright.options.RequestOptions;
import com.qaai.utils.BrowserManager;
import org.testng.annotations.*;

import static org.testng.Assert.*;

/**
 * MODULE 5 — API Testing with Playwright Java
 *
 * Tests REST API at https://reqres.in (free public test API).
 * No browser needed — pure API requests via Playwright's APIRequestContext.
 *
 * Run: mvn test -Dtest=APITest
 *
 * COPILOT EXERCISE:
 *   Ask Copilot Chat: "Add a test for PUT /users/2 to update user details
 *   and verify the updatedAt field is returned"
 */
public class APITest {

    static Playwright          playwright;
    static APIRequestContext   apiContext;
    private final Gson         gson = new Gson();
    private static final String BASE = "https://reqres.in/api";

    @BeforeClass
    public static void setup() {
        playwright = Playwright.create();
        apiContext = playwright.request().newContext(
            new APIRequest.NewContextOptions().setBaseURL(BASE)
        );
    }

    @AfterClass
    public static void teardown() {
        apiContext.dispose();
        playwright.close();
    }

    // ── GET Tests ────────────────────────────────────────────────────────────

    @Test(description = "GET /users?page=2 returns 200 with user list")
    public void testGetUsers() {
        APIResponse response = apiContext.get("/users?page=2");

        assertEquals(response.status(), 200, "Expected 200 OK");

        JsonObject body     = gson.fromJson(response.text(), JsonObject.class);
        JsonArray  users    = body.getAsJsonArray("data");

        assertTrue(users.size() > 0, "Users array should not be empty");

        JsonObject first = users.get(0).getAsJsonObject();
        assertTrue(first.has("id"),         "User should have 'id'");
        assertTrue(first.has("email"),      "User should have 'email'");
        assertTrue(first.has("first_name"), "User should have 'first_name'");
        assertTrue(first.has("last_name"),  "User should have 'last_name'");
    }

    @Test(description = "GET /users/2 returns single user with correct id")
    public void testGetSingleUser() {
        APIResponse response = apiContext.get("/users/2");

        assertEquals(response.status(), 200);
        JsonObject user = gson.fromJson(response.text(), JsonObject.class)
                              .getAsJsonObject("data");
        assertEquals(user.get("id").getAsInt(), 2);
        assertFalse(user.get("email").getAsString().isEmpty());
    }

    @Test(description = "GET /users/999 returns 404 for non-existent user")
    public void testGetNonExistentUser() {
        APIResponse response = apiContext.get("/users/999");
        assertEquals(response.status(), 404, "Non-existent user should return 404");
    }

    // ── POST Tests ───────────────────────────────────────────────────────────

    @Test(description = "POST /users creates user and returns 201 with id")
    public void testCreateUser() {
        String body = gson.toJson(java.util.Map.of(
            "name", "Joyee",
            "job",  "QA Engineer"
        ));

        APIResponse response = apiContext.post("/users",
            RequestOptions.create()
                .setHeader("Content-Type", "application/json")
                .setData(body)
        );

        assertEquals(response.status(), 201, "Create should return 201");

        JsonObject created = gson.fromJson(response.text(), JsonObject.class);
        assertEquals(created.get("name").getAsString(), "Joyee");
        assertEquals(created.get("job").getAsString(),  "QA Engineer");
        assertTrue(created.has("id"),        "Response should include generated id");
        assertTrue(created.has("createdAt"), "Response should include createdAt");
    }

    @Test(description = "POST /login with valid credentials returns token")
    public void testValidLogin() {
        String body = gson.toJson(java.util.Map.of(
            "email",    "eve.holt@reqres.in",
            "password", "cityslicka"
        ));

        APIResponse response = apiContext.post("/login",
            RequestOptions.create()
                .setHeader("Content-Type", "application/json")
                .setData(body)
        );

        assertEquals(response.status(), 200);
        JsonObject result = gson.fromJson(response.text(), JsonObject.class);
        assertTrue(result.has("token"), "Login should return a token");
        assertFalse(result.get("token").getAsString().isBlank(), "Token should not be blank");
    }

    @Test(description = "POST /login without password returns 400 with error")
    public void testLoginMissingPassword() {
        String body = gson.toJson(java.util.Map.of("email", "eve.holt@reqres.in"));

        APIResponse response = apiContext.post("/login",
            RequestOptions.create()
                .setHeader("Content-Type", "application/json")
                .setData(body)
        );

        assertEquals(response.status(), 400);
        JsonObject result = gson.fromJson(response.text(), JsonObject.class);
        assertEquals(result.get("error").getAsString(), "Missing password");
    }

    // ── DELETE Test ──────────────────────────────────────────────────────────

    @Test(description = "DELETE /users/2 returns 204 No Content")
    public void testDeleteUser() {
        APIResponse response = apiContext.delete("/users/2");
        assertEquals(response.status(), 204, "Delete should return 204");
    }
}
