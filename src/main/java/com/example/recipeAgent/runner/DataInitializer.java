package com.example.recipeAgent.runner;

import com.example.recipeAgent.model.product;
import com.example.recipeAgent.repository.productRepo;
import org.springframework.ai.embedding.EmbeddingClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private productRepo productRepository;

    @Autowired(required = false)  // Make embedding optional
    private EmbeddingClient embeddingClient;

    @Override
    public void run(String... args) {
        if (productRepository.count() == 0) {
            System.out.println("🌱 Seeding sample grocery products...");

            List<product> products = List.of(
                    createProduct("P001", "Paneer", "Fresh Indian cottage cheese", "Dairy", 180.0, "grams", 50, true),
                    createProduct("P002", "Tofu", "Firm organic tofu", "Dairy Alternative", 120.0, "grams", 30, true),
                    createProduct("P003", "Heavy Cream", "Amul fresh cream", "Dairy", 45.0, "ml", 20, true),
                    createProduct("P004", "Coconut Milk", "Real Thai coconut milk", "Dairy Alternative", 65.0, "ml", 40, true),
                    createProduct("P005", "Butter", "Amul butter", "Dairy", 50.0, "grams", 60, true),
                    createProduct("P006", "Ghee", "Desi cow ghee", "Dairy", 220.0, "grams", 25, true),
                    createProduct("P007", "Tomato", "Fresh ripe tomatoes", "Vegetables", 40.0, "kg", 100, true),
                    createProduct("P008", "Onion", "Red onions", "Vegetables", 35.0, "kg", 80, true),
                    createProduct("P009", "Cashew", "Whole cashew nuts", "Dry Fruits", 180.0, "grams", 35, true),
                    createProduct("P010", "Basmati Rice", "India Gate basmati rice", "Grains", 120.0, "kg", 50, true)
            );

            productRepository.saveAll(products);
            System.out.println("✅ " + products.size() + " products seeded successfully!");
        } else {
            System.out.println("✅ Products already exist (" + productRepository.count() + " found)");
        }
    }

    private product createProduct(String sku, String name, String description, String category,
                                  Double price, String unit, Integer stock, Boolean inStock) {
        product p = new product();
        p.setSku(sku);
        p.setName(name);
        p.setDescription(description);
        p.setCategory(category);
        p.setPrice(price);
        p.setUnit(unit);
        p.setStockQuantity(stock);
        p.setInStock(inStock);
        p.setEmbedding(null); // Will be null for now due to quota

        // Try to generate embedding only if client is available
        if (embeddingClient != null) {
            try {
                List<Double> embeddingList = embeddingClient.embed(name + " " + description);
                float[] embedding = new float[embeddingList.size()];
                for (int i = 0; i < embeddingList.size(); i++) {
                    embedding[i] = embeddingList.get(i).floatValue();
                }
                p.setEmbedding(embedding);
                System.out.println("   → Generated embedding for: " + name);
            } catch (Exception e) {
                System.err.println("   ⚠️ Could not generate embedding for " + name + " (OpenAI quota issue). Continuing without it.");
            }
        }

        return p;
    }
}