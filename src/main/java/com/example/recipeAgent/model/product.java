package com.example.recipeAgent.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "product")
public class product {
    @Id
    private String sku;
    private String name;
    private String description;
    private String category;
    private Double price;
    private String unit;
    private Integer stockQuantity;
    private Boolean inStock;

    @Column(columnDefinition = "vector(1536)")
    private float[] embedding;
}