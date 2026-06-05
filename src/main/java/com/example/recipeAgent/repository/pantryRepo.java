package com.example.recipeAgent.repository;

import com.example.recipeAgent.model.pantryItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface pantryRepo extends JpaRepository<pantryItem, Long> {
    List<pantryItem> findByUserId(String userId);
    Optional<pantryItem> findByUserIdAndNameIgnoreCase(String userId, String name);
}