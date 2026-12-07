package com.recoia.recommendation.config;

import com.recoia.recommendation.engine.RecommendationEngine;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EngineConfig {

    @Bean
    RecommendationEngine recommendationEngine() {
        return new RecommendationEngine();
    }
}
