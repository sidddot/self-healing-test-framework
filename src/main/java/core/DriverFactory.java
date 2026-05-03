package core;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.time.Duration;
import java.util.Map;

public class DriverFactory {
    @SuppressWarnings("unchecked")
    public static WebDriver create(Map<String, Object> config) {
        WebDriverManager.chromedriver().setup();

        Map<String, Object> browserConfig = (Map<String, Object>) config.get("browser");
        boolean isHeadless = (Boolean) browserConfig.getOrDefault("headless", false);
        int implicitWait = (Integer) browserConfig.getOrDefault("implicit_wait", 5);

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-gpu");
        options.addArguments("--window-size=1920,1080");
        if (isHeadless)
            options.addArguments("--headless");

        WebDriver driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitWait));
        return driver;
    }
}