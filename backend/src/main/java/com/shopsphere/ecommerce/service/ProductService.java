
package com.shopsphere.ecommerce.service;

import com.shopsphere.ecommerce.config.CacheConfig;
import com.shopsphere.ecommerce.dto.request.ProductRequest;
import com.shopsphere.ecommerce.entity.Category;
import com.shopsphere.ecommerce.entity.Product;
import com.shopsphere.ecommerce.exception.ConflictException;
import com.shopsphere.ecommerce.exception.ResourceNotFoundException;
import com.shopsphere.ecommerce.mapper.ProductMapper;
import com.shopsphere.ecommerce.repository.CategoryRepository;
import com.shopsphere.ecommerce.repository.ProductRepository;
import com.shopsphere.ecommerce.specification.ProductSpecifications;

import org.hibernate.Hibernate;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class ProductService {

    private static final int MAX_PAGE_SIZE = 100;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id",
            "name",
            "price",
            "createdAt",
            "stockQuantity"
    );

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository) {

        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @CacheEvict(
            cacheNames = {
                    CacheConfig.PRODUCT_BY_ID,
                    CacheConfig.PRODUCT_PAGES,
                    CacheConfig.PRODUCT_SEARCH,
                    CacheConfig.PRODUCTS_BY_CATEGORY,
                    CacheConfig.ACTIVE_PRODUCTS
            },
            allEntries = true
    )
    public Product createProduct(ProductRequest request) {

        if (productRepository.existsBySku(request.getSku())) {
            throw new ConflictException(
                    "Product SKU already exists: " + request.getSku());
        }

        Category category = getCategory(request.getCategoryId());

        Product product = ProductMapper.toEntity(request);
        product.setCategory(category);

        return productRepository.save(product);
    }

    @Transactional(readOnly = true)
    @Cacheable(
            cacheNames = CacheConfig.PRODUCT_PAGES,
            key = "#page + '-' + #size + '-' + #sortBy + '-' + #direction"
    )
    public Page<Product> getAllProducts(
            int page,
            int size,
            String sortBy,
            String direction) {

        validatePaginationParameters(page, size);
        validateSortingParameters(sortBy, direction);

        Pageable pageable = createPageable(page, size, sortBy, direction);

        Page<Product> products = productRepository.findAll(pageable);
        products.getContent().forEach(this::initializeCategory);

        return products;
    }

    @Transactional(readOnly = true)
    @Cacheable(
            cacheNames = CacheConfig.PRODUCT_SEARCH,
            key = "T(java.util.Objects).toString(#search, '') + '-' + " +
                    "T(java.util.Objects).toString(#categoryId, '') + '-' + " +
                    "T(java.util.Objects).toString(#minPrice, '') + '-' + " +
                    "T(java.util.Objects).toString(#maxPrice, '') + '-' + " +
                    "T(java.util.Objects).toString(#active, '') + '-' + " +
                    "#page + '-' + #size + '-' + #sortBy + '-' + #direction"
    )
    public Page<Product> searchAndFilterProducts(
            String search,
            Long categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean active,
            int page,
            int size,
            String sortBy,
            String direction) {

        validatePaginationParameters(page, size);
        validateSortingParameters(sortBy, direction);
        validatePriceRange(minPrice, maxPrice);

        if (categoryId != null && !categoryRepository.existsById(categoryId)) {
            throw new ResourceNotFoundException(
                    "Category not found with id: " + categoryId);
        }

        Specification<Product> specification =
                Specification.where(
                        ProductSpecifications.hasSearchTerm(search))
                        .and(ProductSpecifications.hasCategory(categoryId))
                        .and(ProductSpecifications.hasMinimumPrice(minPrice))
                        .and(ProductSpecifications.hasMaximumPrice(maxPrice))
                        .and(ProductSpecifications.isActive(active));

        Pageable pageable = createPageable(page, size, sortBy, direction);

        Page<Product> products =
                productRepository.findAll(specification, pageable);

        products.getContent().forEach(this::initializeCategory);

        return products;
    }

    @Transactional(readOnly = true)
    @Cacheable(
            cacheNames = CacheConfig.PRODUCT_BY_ID,
            key = "#id"
    )
    public Product getProductById(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with id: " + id));

        initializeCategory(product);

        return product;
    }

    @CacheEvict(
            cacheNames = {
                    CacheConfig.PRODUCT_BY_ID,
                    CacheConfig.PRODUCT_PAGES,
                    CacheConfig.PRODUCT_SEARCH,
                    CacheConfig.PRODUCTS_BY_CATEGORY,
                    CacheConfig.ACTIVE_PRODUCTS
            },
            allEntries = true
    )
    public Product updateProduct(Long id, ProductRequest request) {

        Product existingProduct = getProductById(id);

        if (!existingProduct.getSku().equalsIgnoreCase(request.getSku())
                && productRepository.existsBySku(request.getSku())) {

            throw new ConflictException(
                    "Product SKU already exists: " + request.getSku());
        }

        Category category = getCategory(request.getCategoryId());

        existingProduct.setName(request.getName());
        existingProduct.setSku(request.getSku());
        existingProduct.setDescription(request.getDescription());
        existingProduct.setPrice(request.getPrice());
        existingProduct.setStockQuantity(request.getStockQuantity());
        existingProduct.setActive(
                request.getActive() == null || request.getActive());
        existingProduct.setCategory(category);

        return productRepository.save(existingProduct);
    }

    @CacheEvict(
            cacheNames = {
                    CacheConfig.PRODUCT_BY_ID,
                    CacheConfig.PRODUCT_PAGES,
                    CacheConfig.PRODUCT_SEARCH,
                    CacheConfig.PRODUCTS_BY_CATEGORY,
                    CacheConfig.ACTIVE_PRODUCTS
            },
            allEntries = true
    )
    public void deleteProduct(Long id) {

        Product product = getProductById(id);
        productRepository.delete(product);
    }

    @Transactional(readOnly = true)
    @Cacheable(
            cacheNames = CacheConfig.PRODUCTS_BY_CATEGORY,
            key = "#categoryId"
    )
    public List<Product> getProductsByCategory(Long categoryId) {

        if (!categoryRepository.existsById(categoryId)) {
            throw new ResourceNotFoundException(
                    "Category not found with id: " + categoryId);
        }

        List<Product> products =
                productRepository.findByCategoryId(categoryId);

        products.forEach(this::initializeCategory);

        return products;
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = CacheConfig.ACTIVE_PRODUCTS)
    public List<Product> getActiveProducts() {

        List<Product> products = productRepository.findByActiveTrue();

        products.forEach(this::initializeCategory);

        return products;
    }

    private void initializeCategory(Product product) {
        Hibernate.initialize(product.getCategory());
    }

    private Category getCategory(Long categoryId) {

        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category not found with id: " + categoryId));
    }

    private Pageable createPageable(
            int page,
            int size,
            String sortBy,
            String direction) {

        Sort.Direction sortDirection =
                Sort.Direction.fromString(direction);

        return PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, sortBy)
        );
    }

    private void validatePaginationParameters(int page, int size) {

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative");
        }

        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and " + MAX_PAGE_SIZE);
        }
    }

    private void validateSortingParameters(
            String sortBy,
            String direction) {

        if (sortBy == null || !ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new IllegalArgumentException(
                    "Invalid sort field. Allowed fields: "
                            + ALLOWED_SORT_FIELDS);
        }

        if (direction == null
                || !(direction.equalsIgnoreCase("asc")
                || direction.equalsIgnoreCase("desc"))) {

            throw new IllegalArgumentException(
                    "Sort direction must be either 'asc' or 'desc'");
        }
    }

    private void validatePriceRange(
            BigDecimal minPrice,
            BigDecimal maxPrice) {

        if (minPrice != null && minPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Minimum price cannot be negative");
        }

        if (maxPrice != null && maxPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Maximum price cannot be negative");
        }

        if (minPrice != null && maxPrice != null
                && minPrice.compareTo(maxPrice) > 0) {

            throw new IllegalArgumentException(
                    "Minimum price cannot be greater than maximum price");
        }
    }
}
