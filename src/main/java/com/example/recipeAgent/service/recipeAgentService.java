package com.example.recipeAgent.service;

import com.example.recipeAgent.DTO.cartResponse;
import com.example.recipeAgent.DTO.explanation;
import com.example.recipeAgent.model.*;
import com.example.recipeAgent.repository.productRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class recipeAgentService {

    @Autowired
    private recipeParserService recipeParserService;

    @Autowired
    private pantryService pantryService;

    @Autowired
    private productService productService;        // ← New injection

    @Autowired
    private substitutionService substitutionEngine;

    private final AtomicLong cartItemIdGenerator = new AtomicLong(1);

    public cartResponse buildCartFromRecipe(String input, String userId) {
        recipe rec = recipeParserService.parseRecipe(input);

        List<IngredientNeed> needs = new ArrayList<>();
        for (ingredient ing : rec.getIngredients()) {
            Double pantryQty = pantryService.getAvailableQuantity(userId, ing.getName());
            if (pantryQty < ing.getQuantity()) {
                Double needQty = ing.getQuantity() - pantryQty;
                needs.add(new IngredientNeed(ing, needQty));
            }
        }

        List<cartItem> cartItems = new ArrayList<>();
        for (IngredientNeed need : needs) {
            product prod = productService.findBestMatch(need.ingredient.getName());  // ← Using vector search

            if (prod == null) {
                System.out.println("⚠️ No product found for: " + need.ingredient.getName());
                continue;
            }

            cartItem item = new cartItem();
            item.setId(cartItemIdGenerator.getAndIncrement());
            item.setOriginalIngredient(need.ingredient.getName());
            item.setQuantity(need.quantityNeeded);
            item.setProduct(prod);

            if (!prod.getInStock()) {
                substitution sub = substitutionEngine.findBestSubstitute(prod, need.ingredient.getName());
                item.setProduct(sub.getProduct());
                item.setSubstitutionReason(sub.getReason());
            } else {
                item.setSubstitutionReason(null);
            }
            cartItems.add(item);
        }

        double total = cartItems.stream()
                .mapToDouble(i -> i.getProduct().getPrice() * i.getQuantity())
                .sum();

        return new cartResponse(cartItems, total);
    }

    public explanation getExplanation(Long cartItemId, List<cartItem> cartItems) {
        for (cartItem item : cartItems) {
            if (item.getId().equals(cartItemId)) {
                return new explanation(
                        item.getOriginalIngredient(),
                        item.getProduct().getName(),
                        item.getSubstitutionReason()
                );
            }
        }
        return null;
    }

    private static class IngredientNeed {
        ingredient ingredient;
        Double quantityNeeded;

        IngredientNeed(ingredient ingredient, Double qty) {
            this.ingredient = ingredient;
            this.quantityNeeded = qty;
        }
    }
}