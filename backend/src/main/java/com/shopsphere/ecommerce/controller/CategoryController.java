package com.shopsphere.ecommerce.controller;

import com.shopsphere.ecommerce.dto.request.CategoryRequest;
import com.shopsphere.ecommerce.dto.response.CategoryResponse;
import com.shopsphere.ecommerce.entity.Category;
import com.shopsphere.ecommerce.mapper.CategoryMapper;
import com.shopsphere.ecommerce.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse createCategory(
            @Valid @RequestBody CategoryRequest request) {

        Category category = categoryService.createCategory(request);

        return CategoryMapper.toResponse(category);
    }

    @GetMapping
    public List<CategoryResponse> getAllCategories() {

        return categoryService.getAllCategories()
                .stream()
                .map(CategoryMapper::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public CategoryResponse getCategoryById(@PathVariable Long id) {

        Category category = categoryService.getCategoryById(id);

        return CategoryMapper.toResponse(category);
    }
}