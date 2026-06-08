# Playwright Java + AI — Test Automation Course
### Learn test automation with Playwright Java, GitHub Copilot, and Claude AI

---

## What You'll Learn

| Module | Topic | File |
|--------|-------|------|
| 1 | Project setup (Maven + Playwright + Claude SDK) | `pom.xml` |
| 2 | First Playwright Java tests with Copilot | `LoginTest.java` |
| 3 | Page Object Model | `LoginPage.java` + `LoginPOMTest.java` |
| 4 | Data-driven tests with `@DataProvider` | `LoginDataDrivenTest.java` |
| 5 | REST API testing | `APITest.java` |
| 6 | Claude AI integration (generate tests, diagnose failures) | `ClaudeHelper.java` + `AITestGeneratorTest.java` |
| 7 | Self-healing tests | `SelfHealingPage.java` + `SelfHealingTest.java` |
| 8 | Full pipeline: ticket → AI generates tests → run | `TestPipeline.java` |

---

## Prerequisites

Install these before cloning:

- **Java 17+** → https://adoptium.net/temurin/releases/
- **Maven 3.8+** → https://maven.apache.org/download.cgi
- **VS Code** → https://code.visualstudio.com/

### VS Code Extensions (install via Ctrl+Shift+X)
- Extension Pack for Java (Microsoft)
- GitHub Copilot (GitHub)
- GitHub Copilot Chat (GitHub)
- Maven for Java (Microsoft)
- Test Runner for Java (Microsoft)

---

## Getting Started

### 1. Clone the repo
```bash
git clone https://github.com/YOUR_USERNAME/playwright-java-ai.git
cd playwright-java-ai
```

### 2. Install Playwright browsers
```bash
mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="install"
```

### 3. Run all tests
```bash
mvn test
```

### 4. Run a specific module
```bash
# Module 2 — Basic login tests
mvn test -Dtest=LoginTest

# Module 3 — Page Object Model
mvn test -Dtest=LoginPOMTest

# Module 4 — Data-driven
mvn test -Dtest=LoginDataDrivenTest

# Module 5 — API tests
mvn test -Dtest=APITest

# Module 6 — AI integration (mock output without API key)
mvn test -Dtest=AITestGeneratorTest

# Module 7 — Self-healing (headed mode so you can watch)
mvn test -Dtest=SelfHealingTest -Dheadless=false
```

### 5. Run with browser visible
```bash
mvn test -Dheadless=false
```

---

## Enable Real Claude AI (Module 6, 7, 8)

Without an API key, the project still works — it returns mock output so all tests pass.
To get real AI-generated responses:

1. Get a **free API key** at https://console.anthropic.com/
2. Set the environment variable:

```bash
# Mac / Linux
export ANTHROPIC_API_KEY=sk-ant-xxxx

# Windows (Command Prompt)
set ANTHROPIC_API_KEY=sk-ant-xxxx

# Windows (PowerShell)
$env:ANTHROPIC_API_KEY="sk-ant-xxxx"
```

3. Run any Module 6+ test — you'll get real Claude responses.

---

## Module 8 — Agentic Pipeline

Run the pipeline to convert a ticket into a full test class:

```bash
mvn exec:java \
  -Dexec.mainClass=com.qaai.utils.TestPipeline \
  -Dexec.classpathScope=test
```

Edit `TICKET` in `TestPipeline.java` to use your own feature/story.

---

## Project Structure

```
playwright-java-ai/
├── pom.xml                          ← Maven dependencies
├── testng.xml                       ← Test suite configuration
├── README.md
└── src/test/java/com/qaai/
    ├── tests/
    │   ├── LoginTest.java           ← Module 2: Basic tests
    │   ├── LoginPOMTest.java        ← Module 3: Page Object Model
    │   ├── LoginDataDrivenTest.java ← Module 4: Data-driven
    │   ├── APITest.java             ← Module 5: API testing
    │   ├── AITestGeneratorTest.java ← Module 6: Claude AI
    │   └── SelfHealingTest.java     ← Module 7: Self-healing
    ├── pages/
    │   └── LoginPage.java           ← POM page class
    ├── utils/
    │   ├── BrowserManager.java      ← Reusable browser setup
    │   ├── ClaudeHelper.java        ← Claude API wrapper
    │   ├── SelfHealingPage.java     ← Self-healing selector logic
    │   └── TestPipeline.java        ← Module 8: Full pipeline
    └── generated/
        └── (AI-generated tests go here)
```

---

## Copilot Tips

Inside any `.java` file, use these in Copilot Chat (`Ctrl+Shift+I`):

```
# Write a test
Write a Playwright Java TestNG test for [describe your feature].
Use the BrowserManager base class.

# Fix a failure
My test fails with: [paste error]. Here's the code: [paste code]. Fix it.

# Add a page object
Create a LoginPage POM for [URL] with elements: [list them].

# Generate test data
Create a @DataProvider with 10 rows for [what you're testing].
Include valid, invalid, and boundary cases.
```

---

## Practice Sites (real sites to test against)

| Site | What to Test |
|------|-------------|
| https://practicetestautomation.com/practice-test-login/ | Login (used in modules 2–4) |
| https://reqres.in | REST API (used in module 5) |
| https://the-internet.herokuapp.com | Various UI patterns |
| https://demoqa.com | Forms, widgets, interactions |
| https://automationexercise.com | Full e-commerce site |

---

## View Test Report

After running tests, open the HTML report:
```bash
# Mac
open target/surefire-reports/index.html

# Windows
start target/surefire-reports/index.html
```

---

## Push to Your Own GitHub

```bash
git init
git add .
git commit -m "Initial commit: Playwright Java + AI test automation course"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/playwright-java-ai.git
git push -u origin main
```

