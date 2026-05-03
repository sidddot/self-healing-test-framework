# Self-Healing Test Automation Framework 🤖✨

A proof-of-concept UI test automation framework that uses a local Large Language Model (LLM) to automatically detect, heal, and log broken web element locators in real-time. 

Built with **Java**, **Selenium WebDriver**, and **Ollama**, this framework eliminates flaky tests caused by minor UI changes without requiring expensive third-party cloud services or complex middleware.

## 🚀 Key Features
* **Zero-Downtime Healing:** If a primary locator fails, the framework intercepts the `NoSuchElementException`, reads the live DOM, and asks the local AI for a working CSS selector to keep the test running.
* **100% Local & Private:** Uses Ollama to run lightweight LLMs directly on your machine. No API keys, no cloud costs, and no sensitive DOM data leaves your local network.
* **Auto-Debiasing & Retries:** Features strict prompt engineering to prevent AI hallucinations and gives the AI multiple attempts to find a working selector.
* **Healing Audit Log:** Every successfully healed locator is logged to a clean JSON file so QA engineers can permanently update the source code the next morning.
* **Allure Integration:** Generates beautiful, detailed HTML reports for every test run.

---

## 🛠️ Tech Stack
* **Language:** Java 17+
* **Browser Automation:** Selenium WebDriver 4
* **Test Runner:** TestNG
* **Build Tool:** Maven
* **AI Engine:** Ollama (Models: Phi-3, Qwen, or Mistral)
* **Reporting:** Allure TestNG
* **HTTP Client:** OkHttp3 (For direct Ollama REST API calls)

---

## 📁 Project Structure
```text
self-healing-test-framework/
├── pom.xml
├── README.md
├── allure-results/                # Auto-generated Allure test data
├── data/
│   └── healing_log.json           # Auto-generated log of all AI fixes
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   ├── core/              # Framework engine (AIHealer, BasePage, Config)
│   │   │   └── pages/             # Page Object Model (POM) classes
│   │   └── resources/
│   │       ├── config.yaml        # Browser & Ollama configuration
│   │       └── locators.yaml      # Centralized UI locators
│   └── test/
│       ├── java/
│       │   └── tests/             # Test classes (Login, Checkout flow)
│       └── resources/
│           └── testng.xml         # Test suite configurations
```

## How to Run Locally

**Ensure Ollama is running:**
```bash
ollama run phi3
```
### Run the self-healing demo:
mvn clean test -Dgroups=healing

### Run end-to-end smoke tests (Checkout flow):
mvn clean test -Dgroups=smoke

### Run all tests:
mvn clean test

allure serve allure-results

Check the Healing Log:
Open data/healing_log.json to see exactly which locators the AI fixed during the test run.
