package com.example.recipeAgent.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class cartItem {
    private product product;
    private Double quantity;
    private String originalIngredient;
    private String substitutionReason;
    private Long id;
}