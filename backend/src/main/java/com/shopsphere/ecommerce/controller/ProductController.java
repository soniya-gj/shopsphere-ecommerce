package com.shopsphere.ecommerce.controller;

import com.shopsphere.ecommerce.dto.request.ProductRequest;
import com.shopsphere.ecommerce.dto.response.ProductPageResponse;
import com.shopsphere.ecommerce.dto.response.ProductResponse;
import com.shopsphere.ecommerce.entity.Product;
import com.shopsphere.ecommerce.mapper.ProductMapper;
import com.shopsphere.ecommerce.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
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
    public ProductPageResponse getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        Page<Product> productPage = productService.getAllProducts(
                page, size, sortBy, direction);

        return toPageResponse(productPage);
    }

    @GetMapping("/search")
    public ProductPageResponse searchAndFilterProducts(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        Page<Product> productPage =
                productService.searchAndFilterProducts(
                        search,
                        categoryId,
                        minPrice,
                        maxPrice,
                        active,
                        page,
                        size,
                        sortBy,
                        direction
                );

        return toPageResponse(productPage);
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

    private ProductPageResponse toPageResponse(Page<Product> productPage) {

        List<ProductResponse> products = productPage.getContent()
                .stream()
                .map(ProductMapper::toResponse)
                .toList();

        return new ProductPageResponse(
                products,
                productPage.getNumber(),
                productPage.getSize(),
                productPage.getTotalElements(),
                productPage.getTotalPages(),
                productPage.isLast()
        );
    }
}