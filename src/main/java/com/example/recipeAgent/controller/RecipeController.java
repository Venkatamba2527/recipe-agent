package com.example.recipeAgent.controller;

import com.example.recipeAgent.DTO.cartResponse;
import com.example.recipeAgent.DTO.explanation;
import com.example.recipeAgent.DTO.recipeRequest;
import com.example.recipeAgent.model.pantryItem;
import com.example.recipeAgent.service.pantryService;
import com.example.recipeAgent.service.recipeAgentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/recipe")
@CrossOrigin(origins = "http://localhost:3000")
public class RecipeController {

    @Autowired
    private recipeAgentService agentService;

    @Autowired
    private pantryService pantryService;

    private java.util.Map<Long, List<com.example.recipeAgent.model.cartItem>> cartStore = new java.util.HashMap<>();
    private Long currentCartId = 1L;

    @PostMapping("/process")
    public ResponseEntity<cartResponse> processRecipe(@RequestBody recipeRequest request) {
        cartResponse cart = agentService.buildCartFromRecipe(request.getInput(), request.getUserId());
        cartStore.put(currentCartId++, cart.getItems());
        return ResponseEntity.ok(cart);
    }

    @GetMapping("/pantry")
    public ResponseEntity<List<pantryItem>> getPantry(@RequestParam String userId) {
        return ResponseEntity.ok(pantryService.getUserPantry(userId));
    }

    @PostMapping("/pantry/add")
    public ResponseEntity<pantryItem> addToPantry(@RequestBody pantryItem item) {
        return ResponseEntity.ok(pantryService.addItem(item));
    }

    @GetMapping("/explain/{cartId}/{itemId}")
    public ResponseEntity<explanation> explain(@PathVariable Long cartId, @PathVariable Long itemId) {
        List<com.example.recipeAgent.model.cartItem> items = cartStore.get(cartId);
        if (items == null) return ResponseEntity.notFound().build();
        explanation exp = agentService.getExplanation(itemId, items);
        return exp != null ? ResponseEntity.ok(exp) : ResponseEntity.notFound().build();
    }
}