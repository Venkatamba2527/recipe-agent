package com.example.recipeAgent.configurations;

import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableTransactionManagement
public class VectorConfig {
    // PGvector is auto-detected via JDBC
}