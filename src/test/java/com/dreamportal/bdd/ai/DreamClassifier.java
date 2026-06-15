package com.dreamportal.bdd.ai;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.dreamportal.bdd.core.ConfigManager;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class DreamClassifier {

    private static final Logger log = LogManager.getLogger(DreamClassifier.class);

    private static final Set<String> POSITIVE = new HashSet<>(Arrays.asList(
            "fly", "flying", "flight", "soar", "winning", "won", "lottery", "swimming", "dolphins",
            "adventure", "travel", "love", "happy", "joy", "peace", "success", "treasure", "magic"));

    private static final Set<String> NEGATIVE = new HashSet<>(Arrays.asList(
            "lost", "maze", "late", "exam", "monster", "chase", "fall", "fear", "nightmare", "dark",
            "snake", "spider", "trapped", "fail", "ghost", "panic", "danger", "terror"));

    private final String provider;
    private final String apiKey;
    private final String model;
    private final String apiUrl;
    private final HttpClient httpClient;

    public DreamClassifier() {
        this.provider = ConfigManager.aiProvider();
        this.apiKey = ConfigManager.openAiKey();
        this.model = ConfigManager.openAiModel();
        this.apiUrl = ConfigManager.openAiUrl();
        this.httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();
    }

    public boolean isUsingOpenAi() {
        if ("local".equals(provider)) {
            return false;
        }
        if ("openai".equals(provider)) {
            return true;
        }
        return apiKey != null && !apiKey.isBlank();
    }

    public ClassificationResult classifyDetailed(String dreamName) {
        if (dreamName == null || dreamName.isBlank()) {
            return new ClassificationResult(DreamCategory.UNKNOWN, "none");
        }
        if (isUsingOpenAi()) {
            try {
                DreamCategory openAi = classifyWithOpenAi(dreamName);
                if (openAi != DreamCategory.UNKNOWN) {
                    return new ClassificationResult(openAi, "openai");
                }
            } catch (Exception e) {
                log.warn("OpenAI classification failed for '{}': {}", dreamName, e.getMessage());
            }
            return new ClassificationResult(classifyLocally(dreamName), "local-fallback");
        }
        return new ClassificationResult(classifyLocally(dreamName), "local");
    }

    public DreamCategory classifyLocally(String dreamName) {
        String[] tokens = dreamName.toLowerCase().split("[^a-z]+");
        int good = 0;
        int bad = 0;
        for (String token : tokens) {
            if (token.isBlank()) {
                continue;
            }
            String singular = token.endsWith("s") && token.length() > 3 ? token.substring(0, token.length() - 1) : token;
            if (POSITIVE.contains(token) || POSITIVE.contains(singular)) {
                good++;
            }
            if (NEGATIVE.contains(token) || NEGATIVE.contains(singular)) {
                bad++;
            }
        }
        if (bad > 0 && bad >= good) {
            return DreamCategory.BAD;
        }
        if (good > 0) {
            return DreamCategory.GOOD;
        }
        return DreamCategory.GOOD;
    }

    private DreamCategory classifyWithOpenAi(String dreamName) throws Exception {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("OPENAI_API_KEY is missing");
        }

        JsonObject system = new JsonObject();
        system.addProperty("role", "system");
        system.addProperty("content", "Classify the dream as one word: Good or Bad. Reply with one word only.");

        JsonObject user = new JsonObject();
        user.addProperty("role", "user");
        user.addProperty("content", "Dream: \"" + dreamName + "\"");

        JsonArray messages = new JsonArray();
        messages.add(system);
        messages.add(user);

        JsonObject payload = new JsonObject();
        payload.addProperty("model", model);
        payload.add("messages", messages);
        payload.addProperty("temperature", 0);
        payload.addProperty("max_tokens", 3);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(apiUrl))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IllegalStateException("OpenAI HTTP " + response.statusCode());
        }

        JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
        String content = json.getAsJsonArray("choices").get(0).getAsJsonObject().getAsJsonObject("message")
                .get("content").getAsString();
        return DreamCategory.fromText(content);
    }
}
