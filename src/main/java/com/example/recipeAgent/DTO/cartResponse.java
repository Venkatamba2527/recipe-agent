package com.example.recipeAgent.DTO;

import com.example.recipeAgent.model.cartItem;
import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

@Data
@AllArgsConstructor
public class cartResponse {
    private List<cartItem> items;
    private Double total;
}