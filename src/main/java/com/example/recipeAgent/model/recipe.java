package com.example.recipeAgent.model;

import lombok.Data;
import java.util.List;

@Data
public class recipe {
    private String name;
    private List<ingredient> ingredients;
}