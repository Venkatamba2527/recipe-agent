package com.example.recipeAgent.runner;

import com.example.recipeAgent.model.product;
import com.example.recipeAgent.repository.productRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class EmbeddingInitializer implements CommandLineRunner {

    @Autowired
    private productRepo productRepository;

    @Override
    public void run(String... args) {
        List<product> products = productRepository.findAll();

        if (products.isEmpty()) {
            System.out.println("⚠️ No products found. Run DataInitializer first.");
            return;
        }

        System.out.println("✅ Found " + products.size() + " products.");
        System.out.println("💡 Vector embeddings will be generated when productService is fully enabled.");
    }
}