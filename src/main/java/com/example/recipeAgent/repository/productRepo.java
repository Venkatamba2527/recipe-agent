package com.example.recipeAgent.repository;

import com.example.recipeAgent.model.product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface productRepo extends JpaRepository<product, String> {
    Optional<product> findByNameIgnoreCase(String name);
    List<product> findByCategoryAndInStockTrue(String category);

    @Query(value = "SELECT * FROM product WHERE LOWER(name) LIKE LOWER(CONCAT('%', :keyword, '%'))", nativeQuery = true)
    List<product> searchByName(@Param("keyword") String keyword);
}