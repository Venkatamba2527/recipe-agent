package com.example.recipeAgent.service;

import com.example.recipeAgent.model.product;
import com.example.recipeAgent.repository.productRepo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.ai.embedding.EmbeddingClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class productService {

    @Autowired(required = false)
    private EmbeddingClient embeddingClient;

    @Autowired
    private productRepo productRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Value("${vector.similarity-threshold:0.70}")
    private double similarityThreshold;

    @Value("${vector.max-results:5}")
    private int maxResults;

    public List<product> semanticSearch(String query, int limit) {
        // If no embedding client or embeddings not available, skip vector search
        if (embeddingClient == null) {
            System.out.println("ℹ️ Embeddings disabled. Using keyword search for: " + query);
            return productRepository.searchByName(query);
        }

        try {
            List<Double> embeddingList = embeddingClient.embed(query);
            float[] queryEmbedding = toFloatArray(embeddingList);

            String sql = """
                SELECT *, (1 - (embedding <=> ?::vector)) as similarity_score
                FROM product 
                WHERE in_stock = true 
                  AND embedding IS NOT NULL
                  AND (1 - (embedding <=> ?::vector)) > ?
                ORDER BY similarity_score DESC 
                LIMIT ?
                """;

            Query nativeQuery = entityManager.createNativeQuery(sql, product.class);
            nativeQuery.setParameter(1, queryEmbedding);
            nativeQuery.setParameter(2, queryEmbedding);
            nativeQuery.setParameter(3, 1.0 - similarityThreshold);
            nativeQuery.setParameter(4, Math.min(limit, maxResults));

            @SuppressWarnings("unchecked")
            List<product> results = nativeQuery.getResultList();

            if (!results.isEmpty()) {
                System.out.println("🔍 Vector search found " + results.size() + " results for: '" + query + "'");
                return results;
            }
        } catch (Exception e) {
            System.err.println("⚠️ Vector search failed: " + e.getMessage() + " → Falling back to keyword search");
        }

        // Fallback
        return productRepository.searchByName(query);
    }

    private float[] toFloatArray(List<Double> list) {
        float[] array = new float[list.size()];
        for (int i = 0; i < list.size(); i++) {
            array[i] = list.get(i).floatValue();
        }
        return array;
    }

    public product findBestMatch(String ingredientName) {
        // Exact match first
        return productRepository.findByNameIgnoreCase(ingredientName)
                .orElseGet(() -> {
                    List<product> results = semanticSearch(ingredientName, 3);
                    return results.isEmpty() ? null : results.get(0);
                });
    }
}