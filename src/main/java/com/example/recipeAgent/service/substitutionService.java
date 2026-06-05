package com.example.recipeAgent.service;

import com.example.recipeAgent.model.product;
import com.example.recipeAgent.model.substitution;
import com.example.recipeAgent.repository.productRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class substitutionService {

    @Autowired
    private productService vectorService;

    @Autowired
    private productRepo productRepository;

    private static final Map<String, List<Map<String, Object>>> RULES = new HashMap<>();
    static {
        RULES.put("paneer", List.of(
                Map.of("product", "tofu", "reason", "High protein, similar texture", "score", 0.9),
                Map.of("product", "cottage cheese", "reason", "Similar milk-based product", "score", 0.85)
        ));
        RULES.put("heavy cream", List.of(
                Map.of("product", "coconut milk", "reason", "Dairy-free, creamy", "score", 0.8),
                Map.of("product", "cashew cream", "reason", "Vegan alternative", "score", 0.85)
        ));
        RULES.put("butter", List.of(
                Map.of("product", "ghee", "reason", "Clarified butter, richer taste", "score", 0.95),
                Map.of("product", "coconut oil", "reason", "Dairy-free, works in baking", "score", 0.7)
        ));
    }

    public substitution findBestSubstitute(product outOfStockProduct, String originalIngredientName) {
        String ingredientLower = originalIngredientName.toLowerCase();

        if (RULES.containsKey(ingredientLower)) {
            for (Map<String, Object> rule : RULES.get(ingredientLower)) {
                String productName = (String) rule.get("product");
                Optional<product> productOpt = productRepository.findByNameIgnoreCase(productName);
                if (productOpt.isPresent() && productOpt.get().getInStock()) {
                    String reason = (String) rule.get("reason");
                    Double score = (Double) rule.get("score");
                    return new substitution(productOpt.get(), reason, score);
                }
            }
        }

        // Fallback
        List<product> products = productRepository.findAll();
        if (!products.isEmpty()) {
            return new substitution(products.get(0), "Suggested alternative", 0.5);
        }

        throw new RuntimeException("No substitute found for: " + originalIngredientName);
    }
}