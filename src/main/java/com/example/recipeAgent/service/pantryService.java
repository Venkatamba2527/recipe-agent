package com.example.recipeAgent.service;

import com.example.recipeAgent.model.pantryItem;
import com.example.recipeAgent.repository.pantryRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class pantryService {

    @Autowired
    private pantryRepo pantryRepository;

    public List<pantryItem> getUserPantry(String userId) {
        return pantryRepository.findByUserId(userId);
    }

    @Transactional
    public pantryItem addItem(pantryItem item) {
        return pantryRepository.save(item);
    }

    public Double getAvailableQuantity(String userId, String ingredientName) {
        return pantryRepository.findByUserIdAndNameIgnoreCase(userId, ingredientName)
                .map(pantryItem::getQuantity)
                .orElse(0.0);
    }
}