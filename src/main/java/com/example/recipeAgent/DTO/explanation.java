package com.example.recipeAgent.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class explanation {
    private String originalIngredient;
    private String substituteProduct;
    private String reason;
}