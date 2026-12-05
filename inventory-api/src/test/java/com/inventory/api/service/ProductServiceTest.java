
package com.inventory.api.service;

import com.inventory.api.dto.ProductRequest;
import com.inventory.api.dto.ProductResponse;
import com.inventory.api.entity.Category;
import com.inventory.api.entity.Product;
import com.inventory.api.exception.DuplicateResourceException;
import com.inventory.api.exception.ResourceNotFoundException;
import com.inventory.api.repository.CategoryRepository;
import com.inventory.api.repository.ProductRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import static org.mockito.ArgumentMatchers.anyLong;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private ProductService productService;

    private Category category;
    private ProductRequest request;
    private Product product;

    @BeforeEach
    void setUp() throws Exception {

        category = new Category();
        category.setName("Electronics");
        category.setDescription("Electronic devices");

        Field idField = Category.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(category, 1L);

        request = new ProductRequest(
                "Mechanical Keyboard",
                "RGB mechanical keyboard",
                "TECH-001",
                new BigDecimal("450.00"),
                20,
                1L
        );

        product = new Product();
        product.setId(1L);
        product.setName("Mechanical Keyboard");
        product.setDescription("RGB mechanical keyboard");
        product.setSku("TECH-001");
        product.setPrice(new BigDecimal("450.00"));
        product.setStock(20);
        product.setCategoryRelation(category);
    }

    // ==========================================
    // CREATE PRODUCT
    // ==========================================

    @Test
    void shouldCreateProductSuccessfully() {

        when(productRepository.existsBySku("TECH-001"))
                .thenReturn(false);

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> {
                    Product saved = invocation.getArgument(0);
                    saved.setId(1L);
                    return saved;
                });

        ProductResponse response =
                productService.createProduct(request);

        assertNotNull(response);
        assertEquals("Mechanical Keyboard", response.name());
        assertEquals("TECH-001", response.sku());
        assertEquals(new BigDecimal("450.00"), response.price());
        assertEquals(20, response.stock());
        assertEquals(1L, response.categoryId());
        assertEquals("Electronics", response.categoryName());

        verify(productRepository).save(any(Product.class));
    }

    @Test
    void shouldThrowExceptionWhenSkuAlreadyExists() {

        when(productRepository.existsBySku("TECH-001"))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> productService.createProduct(request)
        );

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void shouldThrowExceptionWhenCategoryDoesNotExist() {

        when(productRepository.existsBySku("TECH-001"))
                .thenReturn(false);

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> productService.createProduct(request)
        );

        verify(productRepository, never()).save(any(Product.class));
    }

    // ==========================================
    // GET ALL PRODUCTS
    // ==========================================

    @Test
    void shouldGetAllProductsSuccessfully() {

        when(productRepository.findAll())
                .thenReturn(List.of(product));

        List<ProductResponse> response =
                productService.getAllProducts();

        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals("Mechanical Keyboard", response.get(0).name());
        assertEquals(1L, response.get(0).categoryId());

        verify(productRepository).findAll();
    }

    @Test
    void shouldReturnEmptyListWhenNoProductsExist() {

        when(productRepository.findAll())
                .thenReturn(List.of());

        List<ProductResponse> response =
                productService.getAllProducts();

        assertNotNull(response);
        assertTrue(response.isEmpty());
    }

    // ==========================================
    // GET PRODUCT BY ID
    // ==========================================

    @Test
    void shouldGetProductByIdSuccessfully() {

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        ProductResponse response =
                productService.getProductById(1L);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("Mechanical Keyboard", response.name());

        verify(productRepository).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenProductDoesNotExist() {

        when(productRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> productService.getProductById(99L)
        );
    }

    // ==========================================
    // UPDATE PRODUCT
    // ==========================================

    @Test
    void shouldUpdateProductSuccessfully() {

        ProductRequest updateRequest = new ProductRequest(
                "Updated Keyboard",
                "Updated description",
                "TECH-002",
                new BigDecimal("550.00"),
                30,
                1L
        );

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        when(productRepository.existsBySku("TECH-002"))
                .thenReturn(false);

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponse response =
                productService.updateProduct(1L, updateRequest);

        assertNotNull(response);
        assertEquals("Updated Keyboard", response.name());
        assertEquals("TECH-002", response.sku());
        assertEquals(new BigDecimal("550.00"), response.price());
        assertEquals(30, response.stock());

        verify(productRepository).save(product);
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonExistingProduct() {

        when(productRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> productService.updateProduct(99L, request)
        );

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void shouldThrowExceptionWhenUpdatingWithDuplicateSku() {

        ProductRequest updateRequest = new ProductRequest(
                "Updated Keyboard",
                "Updated description",
                "TECH-002",
                new BigDecimal("550.00"),
                30,
                1L
        );

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        when(productRepository.existsBySku("TECH-002"))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> productService.updateProduct(1L, updateRequest)
        );

        verify(productRepository, never()).save(any(Product.class));
    }

    // ==========================================
    // DELETE PRODUCT
    // ==========================================

    @Test
    void shouldDeleteProductSuccessfully() {

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        productService.deleteProduct(1L);

        verify(productRepository).delete(product);
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistingProduct() {

        when(productRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> productService.deleteProduct(99L)
        );

        verify(productRepository, never()).delete(any(Product.class));
    }

    @Test
    void shouldFilterProductsSuccessfully() {
        Page<Product> productPage = new PageImpl<>(
                List.of(product),
                PageRequest.of(0, 10),
                1
        );

        when(productRepository.findAll(
                any(Specification.class),
                any(Pageable.class)
        )).thenReturn(productPage);

        Page<ProductResponse> result = productService.filterProducts(
                null,
                null,
                null,
                null,
                null,
                null,
                0,
                10,
                "name",
                "asc"
        );

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        assertEquals("Mechanical Keyboard", result.getContent().get(0).name());

        verify(productRepository).findAll(
                any(Specification.class),
                any(Pageable.class)
        );
    }

    @Test
    void shouldUseDefaultSortFieldWhenSortFieldIsInvalid() {

        Page<Product> productPage = new PageImpl<>(
                List.of(product),
                PageRequest.of(
                        0,
                        10,
                        Sort.by(Sort.Direction.ASC, "createdAt")
                ),
                1
        );

        when(productRepository.findAll(
                any(Specification.class),
                any(Pageable.class)
        )).thenReturn(productPage);

        Page<ProductResponse> result =
                productService.filterProducts(
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        0,
                        10,
                        "invalidField",
                        "asc"
                );

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());

        verify(productRepository).findAll(
                any(Specification.class),
                argThat((Pageable pageable) ->
                        pageable.getSort().getOrderFor("createdAt") != null
                                && pageable.getSort().getOrderFor("invalidField") == null
                )
        );
    }

    @Test
    void shouldThrowExceptionWhenMinimumPriceIsGreaterThanMaximumPrice() {
        assertThrows(IllegalArgumentException.class, () ->
                productService.filterProducts(
                        null,
                        null,
                        new BigDecimal("500.00"),
                        new BigDecimal("100.00"),
                        null,
                        null,
                        0,
                        10,
                        "name",
                        "asc"
                )
        );

        verify(productRepository, never()).findAll(
                any(Specification.class),
                any(Pageable.class)
        );
    }

    @Test
    void shouldThrowExceptionWhenMinimumStockIsGreaterThanMaximumStock() {
        assertThrows(IllegalArgumentException.class, () ->
                productService.filterProducts(
                        null,
                        null,
                        null,
                        null,
                        50,
                        10,
                        0,
                        10,
                        "name",
                        "asc"
                )
        );

        verify(productRepository, never()).findAll(
                any(Specification.class),
                any(Pageable.class)
        );
    }

    @Test
    void shouldSearchProductsByNameSuccessfully() {

        when(productRepository.findByNameContainingIgnoreCase("Keyboard"))
                .thenReturn(List.of(product));

        List<ProductResponse> response =
                productService.searchProducts("Keyboard");

        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals("Mechanical Keyboard", response.get(0).name());

        verify(productRepository)
                .findByNameContainingIgnoreCase("Keyboard");
    }

    @Test
    void shouldReturnEmptyListWhenSearchHasNoResults() {

        when(productRepository.findByNameContainingIgnoreCase("Laptop"))
                .thenReturn(List.of());

        List<ProductResponse> response =
                productService.searchProducts("Laptop");

        assertNotNull(response);
        assertTrue(response.isEmpty());
    }

    @Test
    void shouldGetProductsByCategorySuccessfully() {

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(productRepository.findByCategoryRelationId(1L))
                .thenReturn(List.of(product));

        List<ProductResponse> response =
                productService.getProductsByCategory(1L);

        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals("Mechanical Keyboard", response.get(0).name());
        assertEquals(1L, response.get(0).categoryId());

        verify(productRepository).findByCategoryRelationId(1L);
    }

    @Test
    void shouldThrowExceptionWhenGettingProductsFromNonExistingCategory() {

        when(categoryRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> productService.getProductsByCategory(99L)
        );

        verify(productRepository, never())
                .findByCategoryRelationId(anyLong());
    }

    @Test
    void shouldGetProductsPaginatedSuccessfully() {

        Pageable pageable = PageRequest.of(0, 10);

        Page<Product> productPage = new PageImpl<>(
                List.of(product),
                pageable,
                1
        );

        when(productRepository.findAll(pageable))
                .thenReturn(productPage);

        Page<ProductResponse> response =
                productService.getProductsPaginated(pageable);

        assertNotNull(response);
        assertEquals(1, response.getTotalElements());
        assertEquals(1, response.getTotalPages());
        assertEquals(0, response.getNumber());
        assertEquals(10, response.getSize());

        assertEquals(
                "Mechanical Keyboard",
                response.getContent().get(0).name()
        );

        verify(productRepository).findAll(pageable);
    }

    @Test
    void shouldReturnEmptyPageWhenNoProductsExist() {

        Pageable pageable = PageRequest.of(0, 10);

        Page<Product> emptyPage = new PageImpl<>(
                List.of(),
                pageable,
                0
        );

        when(productRepository.findAll(pageable))
                .thenReturn(emptyPage);

        Page<ProductResponse> response =
                productService.getProductsPaginated(pageable);

        assertNotNull(response);
        assertTrue(response.isEmpty());
        assertEquals(0, response.getTotalElements());
    }

}
