package core;

import org.yaml.snakeyaml.Yaml;
import java.io.InputStream;
import java.util.Map;

public class ConfigLoader {
    private static Map<String, Object> config;
    private static Map<String, Object> locators;

    static {
        Yaml yaml = new Yaml();
        try (InputStream configStream = ConfigLoader.class.getClassLoader().getResourceAsStream("config.yaml");
                InputStream locatorsStream = ConfigLoader.class.getClassLoader().getResourceAsStream("locators.yaml")) {
            config = yaml.load(configStream);
            locators = yaml.load(locatorsStream);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load YAML configurations", e);
        }
    }

    public static Map<String, Object> getConfig() {
        return config;
    }

    public static Map<String, Object> getLocators() {
        return locators;
    }

    @SuppressWarnings("unchecked")
    public static Map<String, String> getPageLocators(String pageName) {
        return (Map<String, String>) locators.get(pageName);
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> getOllamaConfig() {
        return (Map<String, Object>) config.get("ollama");
    }
}