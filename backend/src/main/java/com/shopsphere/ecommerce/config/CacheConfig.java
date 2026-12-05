
package com.shopsphere.ecommerce.config;

import com.github.benmanes.caffeine.cache.Caffeine;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

@Configuration
@EnableCaching
public class CacheConfig {

    public static final String PRODUCT_BY_ID = "productById";
    public static final String PRODUCT_PAGES = "productPages";
    public static final String PRODUCT_SEARCH = "productSearch";
    public static final String PRODUCTS_BY_CATEGORY = "productsByCategory";
    public static final String ACTIVE_PRODUCTS = "activeProducts";

    public static final String CATEGORY_BY_ID = "categoryById";
    public static final String ALL_CATEGORIES = "allCategories";

    @Bean
    public CacheManager cacheManager() {

        CaffeineCacheManager cacheManager =
                new CaffeineCacheManager();

        cacheManager.setCaffeine(
                Caffeine.newBuilder()
                        .maximumSize(500)
                        .expireAfterWrite(30, TimeUnit.SECONDS)
                        .recordStats()
        );

        cacheManager.setCacheNames(java.util.List.of(
                PRODUCT_BY_ID,
                PRODUCT_PAGES,
                PRODUCT_SEARCH,
                PRODUCTS_BY_CATEGORY,
                ACTIVE_PRODUCTS,
                CATEGORY_BY_ID,
                ALL_CATEGORIES
        ));

        return cacheManager;
    }
}
