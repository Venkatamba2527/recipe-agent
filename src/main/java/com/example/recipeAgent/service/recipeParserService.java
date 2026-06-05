package com.example.recipeAgent.service;

import com.example.recipeAgent.model.ingredient;
import com.example.recipeAgent.model.recipe;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.jsoup.Jsoup;
import org.springframework.ai.chat.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class recipeParserService {

    @Autowired
    private ChatClient chatClient;

    private final ObjectMapper mapper = new ObjectMapper();

    public recipe parseRecipe(String input) {
        String textToParse = input;
        if (input.startsWith("http://") || input.startsWith("https://")) {
            textToParse = scrapeTextFromUrl(input);
        }

        String systemPrompt = """
            You are a recipe parser. Extract ingredients from the recipe text below.
            Return ONLY valid JSON with this exact structure:
            {
                "name": "Recipe Name",
                "ingredients": [
                    {"name": "tomato", "quantity": 2.0, "unit": "pieces"},
                    {"name": "paneer", "quantity": 200.0, "unit": "grams"}
                ]
            }
            If quantity not specified, use 1.0 and unit "as needed".
            """;

        try {
            org.springframework.ai.chat.ChatResponse response = chatClient.call(
                    new Prompt(new UserMessage(systemPrompt + "\n\nRecipe:\n" + textToParse))
            );

            String content = response.getResult().getOutput().getContent();
            content = content.replace("```json", "").replace("```", "").trim();

            JsonNode root = mapper.readTree(content);
            recipe rec = new recipe();
            rec.setName(root.get("name").asText());
            List<ingredient> ingredients = new ArrayList<>();
            for (JsonNode ingNode : root.get("ingredients")) {
                ingredient ing = new ingredient();
                ing.setName(ingNode.get("name").asText());
                ing.setQuantity(ingNode.get("quantity").asDouble());
                ing.setUnit(ingNode.get("unit").asText());
                ingredients.add(ing);
            }
            rec.setIngredients(ingredients);
            return rec;
        } catch (Exception e) {
            // Fallback to mock data
            recipe rec = new recipe();
            rec.setName("Sample Recipe");
            List<ingredient> ingredients = new ArrayList<>();
            ingredient ing = new ingredient();
            ing.setName("paneer");
            ing.setQuantity(200.0);
            ing.setUnit("grams");
            ingredients.add(ing);
            rec.setIngredients(ingredients);
            return rec;
        }
    }

    private String scrapeTextFromUrl(String urlString) {
        try {
            var doc = Jsoup.connect(urlString).get();
            String title = doc.title();
            String body = doc.body().text();
            if (body.length() > 4000) body = body.substring(0, 4000);
            return "Title: " + title + "\n" + body;
        } catch (Exception e) {
            throw new RuntimeException("Failed to scrape URL: " + urlString, e);
        }
    }
}