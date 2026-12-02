package com.shopsphere.ecommerce.mapper;

import com.shopsphere.ecommerce.dto.request.CategoryRequest;
import com.shopsphere.ecommerce.dto.response.CategoryResponse;
import com.shopsphere.ecommerce.entity.Category;

public final class CategoryMapper {

    private CategoryMapper() {
    }

    public static Category toEntity(CategoryRequest request) {

        Category category = new Category();
        category.setName(request.getName());
        category.setDescription(request.getDescription());
        category.setActive(
                request.getActive() == null || request.getActive());

        return category;
    }

    public static CategoryResponse toResponse(Category category) {

        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription(),
                category.getActive(),
                category.getCreatedAt(),
                category.getUpdatedAt());
    }
}