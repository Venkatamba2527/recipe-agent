package com.example.recipeAgent.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class substitution {
    private product product;
    private String reason;
    private Double confidenceScore;
}