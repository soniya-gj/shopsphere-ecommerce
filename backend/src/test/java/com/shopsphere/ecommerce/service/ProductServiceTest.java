
package com.shopsphere.ecommerce.service;

import com.shopsphere.ecommerce.dto.request.ProductRequest;
import com.shopsphere.ecommerce.entity.Category;
import com.shopsphere.ecommerce.entity.Product;
import com.shopsphere.ecommerce.exception.ConflictException;
import com.shopsphere.ecommerce.exception.ResourceNotFoundException;
import com.shopsphere.ecommerce.repository.CategoryRepository;
import com.shopsphere.ecommerce.repository.ProductRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private ProductService productService;

    private Category category;

    @BeforeEach
    void setUp() {
        category = new Category("Electronics", "Electronic products");
    }

    @Test
    void createProductShouldSaveProductWhenSkuIsUnique() {
        ProductRequest request = validProductRequest();

        when(productRepository.existsBySku("PHONE-001")).thenReturn(false);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Product result = productService.createProduct(request);

        assertEquals("Smartphone", result.getName());
        assertEquals("PHONE-001", result.getSku());
        assertEquals(new BigDecimal("499.99"), result.getPrice());
        assertSame(category, result.getCategory());
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void createProductShouldRejectDuplicateSku() {
        ProductRequest request = validProductRequest();
        when(productRepository.existsBySku("PHONE-001")).thenReturn(true);

        assertThrows(
                ConflictException.class,
                () -> productService.createProduct(request)
        );

        verify(productRepository, never()).save(any(Product.class));
        verify(categoryRepository, never()).findById(anyLong());
    }

    @Test
    void createProductShouldRejectUnknownCategory() {
        ProductRequest request = validProductRequest();

        when(productRepository.existsBySku("PHONE-001")).thenReturn(false);
        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> productService.createProduct(request)
        );

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void getProductByIdShouldReturnExistingProduct() {
        Product product = new Product(
                "Smartphone",
                "PHONE-001",
                "Test phone",
                new BigDecimal("499.99"),
                10,
                category
        );

        when(productRepository.findById(5L)).thenReturn(Optional.of(product));

        Product result = productService.getProductById(5L);

        assertSame(product, result);
    }

    @Test
    void getProductByIdShouldThrowWhenProductDoesNotExist() {
        when(productRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> productService.getProductById(404L)
        );
    }

    @Test
    void getAllProductsShouldUseRequestedPaginationAndSorting() {
        Page<Product> expected = new PageImpl<>(List.of());

        when(productRepository.findAll(any(PageRequest.class)))
                .thenReturn(expected);

        Page<Product> result =
                productService.getAllProducts(1, 20, "price", "desc");

        assertSame(expected, result);

        verify(productRepository).findAll(
                PageRequest.of(1, 20, Sort.by(Sort.Direction.DESC, "price"))
        );
    }

    @Test
    void getAllProductsShouldRejectNegativePage() {
        assertThrows(
                IllegalArgumentException.class,
                () -> productService.getAllProducts(-1, 20, "price", "asc")
        );

        verifyNoInteractions(productRepository);
    }

    @Test
    void getAllProductsShouldRejectPageSizeAboveLimit() {
        assertThrows(
                IllegalArgumentException.class,
                () -> productService.getAllProducts(0, 101, "price", "asc")
        );

        verifyNoInteractions(productRepository);
    }

    @Test
    void getAllProductsShouldRejectUnsupportedSortField() {
        assertThrows(
                IllegalArgumentException.class,
                () -> productService.getAllProducts(0, 20, "password", "asc")
        );

        verifyNoInteractions(productRepository);
    }

    @Test
    void searchShouldRejectInvalidPriceRange() {
        assertThrows(
                IllegalArgumentException.class,
                () -> productService.searchAndFilterProducts(
                        null,
                        null,
                        new BigDecimal("500.00"),
                        new BigDecimal("100.00"),
                        true,
                        0,
                        20,
                        "price",
                        "asc"
                )
        );

        verifyNoInteractions(productRepository);
    }

    @Test
    void getProductsByCategoryShouldRejectUnknownCategory() {
        when(categoryRepository.existsById(99L)).thenReturn(false);

        assertThrows(
                ResourceNotFoundException.class,
                () -> productService.getProductsByCategory(99L)
        );

        verify(productRepository, never()).findByCategoryId(anyLong());
    }

    private ProductRequest validProductRequest() {
        ProductRequest request = new ProductRequest();

        request.setName("Smartphone");
        request.setSku("PHONE-001");
        request.setDescription("Test phone");
        request.setPrice(new BigDecimal("499.99"));
        request.setStockQuantity(10);
        request.setActive(true);
        request.setCategoryId(1L);

        return request;
    }
}
