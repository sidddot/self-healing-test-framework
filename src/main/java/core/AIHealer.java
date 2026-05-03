package core;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;

import java.util.Map;
import java.util.concurrent.TimeUnit;

public class AIHealer {
    private final OkHttpClient client;
    private final String url;
    private final String model;
    private final ObjectMapper mapper;

    public AIHealer(Map<String, Object> config) {
        int timeout = (Integer) config.getOrDefault("timeout", 30);
        this.client = new OkHttpClient.Builder()
                .readTimeout(timeout, TimeUnit.SECONDS)
                .build();
        this.url = (String) config.get("url");
        this.model = (String) config.get("model");
        this.mapper = new ObjectMapper();
    }

    public String heal(String pageSource, String elementName) {
        String truncatedSource = pageSource.length() > 8000 ? pageSource.substring(0, 8000) : pageSource;

        String cleanName = elementName.replace("_", " ");

        // Give the AI a strict formatting rule (backticks)
        String prompt = "Find the locator for the UI element for: '" + cleanName + "'\n\n" +
                "HTML context:\n" + truncatedSource + "\n\n" +
                "INSTRUCTIONS:\n" +
                "1. Return ONLY a single, valid CSS selector or ID.\n" +
                "2. Look closely at 'id', 'name', or 'data-test' attributes.\n" +
                "3. YOU MUST ENCLOSE THE SELECTOR IN BACKTICKS. Example: `#login-button` or `.submit-btn`.\n" +
                "4. No explanations.";

        try {
            String jsonPayload = mapper.writeValueAsString(Map.of(
                    "model", model,
                    "prompt", prompt,
                    "stream", false));

            RequestBody body = RequestBody.create(jsonPayload, MediaType.parse("application/json"));
            Request request = new Request.Builder().url(url).post(body).build();

            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful())
                    return null;

                JsonNode root = mapper.readTree(response.body().string());
                String aiResponse = root.get("response").asText();
                return cleanResponse(aiResponse);
            }
        } catch (Exception e) {
            System.err.println("Ollama healing failed: " + e.getMessage());
            return null;
        }
    }

    private String cleanResponse(String raw) {
        // 1. Strip away any markdown code blocks (```css)
        String cleaned = raw.replaceAll("```[a-zA-Z]*", "").replaceAll("```", "");

        // 2. Destroy any CSS style bodies (everything between { and })
        cleaned = cleaned.replaceAll("(?s)\\{.*?\\}", "");

        // 3. Clean up the edges
        cleaned = cleaned.trim();

        // 4. If the AI prefixed the answer with the word "css", chop it off
        if (cleaned.toLowerCase().startsWith("css")) {
            cleaned = cleaned.substring(3).trim();
        }

        // 5. Remove any quotes, and strictly grab ONLY the first line of text left over
        cleaned = cleaned.replace("\"", "").replace("'", "").trim();

        return cleaned.split("\n")[0].trim();
    }
}