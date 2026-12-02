package com.shopsphere.ecommerce.controller;

import com.shopsphere.ecommerce.dto.request.ProductRequest;
import com.shopsphere.ecommerce.dto.response.ProductResponse;
import com.shopsphere.ecommerce.entity.Product;
import com.shopsphere.ecommerce.mapper.ProductMapper;
import com.shopsphere.ecommerce.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse createProduct(
            @Valid @RequestBody ProductRequest request) {

        Product product = productService.createProduct(request);

        return ProductMapper.toResponse(product);
    }

    @GetMapping
    public List<ProductResponse> getAllProducts() {

        return productService.getAllProducts()
                .stream()
                .map(ProductMapper::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public ProductResponse getProductById(@PathVariable Long id) {

        Product product = productService.getProductById(id);

        return ProductMapper.toResponse(product);
    }

    @PutMapping("/{id}")
    public ProductResponse updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {

        Product product = productService.updateProduct(id, request);

        return ProductMapper.toResponse(product);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
    }

    @GetMapping("/category/{categoryId}")
    public List<ProductResponse> getProductsByCategory(
            @PathVariable Long categoryId) {

        return productService.getProductsByCategory(categoryId)
                .stream()
                .map(ProductMapper::toResponse)
                .toList();
    }

    @GetMapping("/active")
    public List<ProductResponse> getActiveProducts() {

        return productService.getActiveProducts()
                .stream()
                .map(ProductMapper::toResponse)
                .toList();
    }
}