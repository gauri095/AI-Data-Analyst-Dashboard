package com.gauri.demo.demo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Bean;

/**
 * Configuration for caching
 */
@Configuration
@org.springframework.cache.annotation.EnableCaching
public class CacheConfig {
    
    @Bean
    public org.springframework.cache.CacheManager cacheManager() {
        return new org.springframework.cache.concurrent.ConcurrentMapCacheManager(
                "analyses",
                "fileMetadata",
                "queryResults",
                "interpretations"
        );
    }
}