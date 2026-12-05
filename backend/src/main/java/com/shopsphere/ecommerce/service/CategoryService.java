
package com.shopsphere.ecommerce.service;

import com.shopsphere.ecommerce.config.CacheConfig;
import com.shopsphere.ecommerce.dto.request.CategoryRequest;
import com.shopsphere.ecommerce.entity.Category;
import com.shopsphere.ecommerce.exception.ConflictException;
import com.shopsphere.ecommerce.exception.ResourceNotFoundException;
import com.shopsphere.ecommerce.mapper.CategoryMapper;
import com.shopsphere.ecommerce.repository.CategoryRepository;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @CacheEvict(
            cacheNames = CacheConfig.ALL_CATEGORIES,
            allEntries = true
    )
    public Category createCategory(CategoryRequest request) {

        if (categoryRepository.existsByNameIgnoreCase(request.getName())) {
            throw new ConflictException(
                    "Category already exists: " + request.getName());
        }

        Category category = CategoryMapper.toEntity(request);

        return categoryRepository.save(category);
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = CacheConfig.ALL_CATEGORIES)
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    @Transactional(readOnly = true)
    @Cacheable(
            cacheNames = CacheConfig.CATEGORY_BY_ID,
            key = "#id"
    )
    public Category getCategoryById(Long id) {

        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category not found with id: " + id));
    }
}
