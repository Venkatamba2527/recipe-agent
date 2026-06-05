package com.example.recipeAgent.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ingredient {
    private String name;
    private Double quantity;
    private String unit;
}