package core;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BasePage {
    protected WebDriver driver;
    protected String pageName;
    protected Map<String, String> locators;
    protected AIHealer healer;

    public BasePage(WebDriver driver, String pageName) {
        this.driver = driver;
        this.pageName = pageName;
        // Copy to allow override during test
        this.locators = new HashMap<>(ConfigLoader.getPageLocators(pageName));
        this.healer = new AIHealer(ConfigLoader.getOllamaConfig());
    }

    public static By detectBy(String selector) {
        if (selector.startsWith("/") || selector.startsWith("(")) {
            return By.xpath(selector);
        } else if (selector.contains("#") || selector.contains(".") || selector.contains("[") || selector.contains(" ")
                || selector.contains(">")) {
            return By.cssSelector(selector);
        } else {
            return By.id(selector);
        }
    }

    public void overrideLocator(String elementName, String newSelector) {
        locators.put(elementName, newSelector);
    }

    public WebElement find(String elementName) {
        String originalSelector = locators.get(elementName);
        if (originalSelector == null)
            throw new IllegalArgumentException("Locator not found: " + elementName);

        try {
            return driver.findElement(detectBy(originalSelector));
        } catch (NoSuchElementException e) {
            System.out.println(
                    "Element not found: " + elementName + " (" + originalSelector + "). Initiating AI Healing...");

            // Give the AI 3 attempts to find a working selector
            for (int attempt = 1; attempt <= 3; attempt++) {
                System.out.println("AI Healing attempt " + attempt + " of 3...");
                String healedSelector = healer.heal(driver.getPageSource(), elementName);

                if (healedSelector != null && !healedSelector.isEmpty()) {
                    try {
                        WebElement element = driver.findElement(detectBy(healedSelector));
                        logHealing(elementName, originalSelector, healedSelector);
                        locators.put(elementName, healedSelector); // Update in memory
                        System.out.println("Successfully healed locator! New selector: " + healedSelector);
                        return element; // Test continues flawlessly!
                    } catch (NoSuchElementException ex) {
                        System.out.println(
                                "AI suggested a bad selector: " + healedSelector + ". Asking it to try again...");
                    }
                }
            }
            throw new NoSuchElementException(
                    "Failed to find element and AI could not heal after 3 attempts: " + originalSelector, e);
        }
    }

    public List<WebElement> findAll(String elementName) {
        return driver.findElements(detectBy(locators.get(elementName)));
    }

    private void logHealing(String elementName, String original, String healed) {
        File logFile = new File("data/healing_log.json");
        logFile.getParentFile().mkdirs();
        ObjectMapper mapper = new ObjectMapper();
        ArrayNode rootArray;

        try {
            if (logFile.exists() && logFile.length() > 0) {
                rootArray = (ArrayNode) mapper.readTree(logFile);
            } else {
                rootArray = mapper.createArrayNode();
            }

            ObjectNode logEntry = mapper.createObjectNode();
            logEntry.put("page", pageName);
            logEntry.put("element", elementName);
            logEntry.put("original", original);
            logEntry.put("healed", healed);

            rootArray.add(logEntry);
            mapper.writerWithDefaultPrettyPrinter().writeValue(logFile, rootArray);
        } catch (IOException e) {
            System.err.println("Failed to write to healing log: " + e.getMessage());
        }
    }
}