
package com.inventory.api.service;

import com.inventory.api.dto.CategoryRequest;
import com.inventory.api.dto.CategoryResponse;
import com.inventory.api.entity.Category;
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
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private CategoryService categoryService;

    private Category category;
    private CategoryRequest request;

    @BeforeEach
    void setUp() throws Exception {

        category = new Category();
        category.setName("Electronics");
        category.setDescription("Electronic devices");

        Field idField = Category.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(category, 1L);

        request = new CategoryRequest(
                "Electronics",
                "Electronic devices"
        );
    }

    // ==========================================
    // CREATE CATEGORY
    // ==========================================

    @Test
    void shouldCreateCategorySuccessfully() {

        when(categoryRepository.existsByNameIgnoreCase("Electronics"))
                .thenReturn(false);

        when(categoryRepository.save(any(Category.class)))
                .thenAnswer(invocation -> {
                    Category saved = invocation.getArgument(0);

                    Field idField = Category.class.getDeclaredField("id");
                    idField.setAccessible(true);
                    idField.set(saved, 1L);

                    return saved;
                });

        CategoryResponse response =
                categoryService.createCategory(request);

        assertNotNull(response);
        assertEquals("Electronics", response.name());
        assertEquals("Electronic devices", response.description());
        assertEquals(1L, response.id());

        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    void shouldTrimCategoryNameWhenCreating() {

        CategoryRequest trimRequest = new CategoryRequest(
                "  Electronics  ",
                "Electronic devices"
        );

        when(categoryRepository.existsByNameIgnoreCase("Electronics"))
                .thenReturn(false);

        when(categoryRepository.save(any(Category.class)))
                .thenAnswer(invocation -> {
                    Category saved = invocation.getArgument(0);
                    saved.setName("Electronics");
                    return saved;
                });

        CategoryResponse response =
                categoryService.createCategory(trimRequest);

        assertEquals("Electronics", response.name());
    }

    @Test
    void shouldThrowExceptionWhenCreatingDuplicateCategory() {

        when(categoryRepository.existsByNameIgnoreCase("Electronics"))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> categoryService.createCategory(request)
        );

        verify(categoryRepository, never()).save(any(Category.class));
    }

    // ==========================================
    // GET ALL CATEGORIES
    // ==========================================

    @Test
    void shouldGetAllCategoriesSuccessfully() {

        when(categoryRepository.findAll())
                .thenReturn(List.of(category));

        List<CategoryResponse> response =
                categoryService.getAllCategories();

        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals("Electronics", response.get(0).name());
        assertEquals(1L, response.get(0).id());

        verify(categoryRepository).findAll();
    }

    @Test
    void shouldReturnEmptyListWhenNoCategoriesExist() {

        when(categoryRepository.findAll())
                .thenReturn(List.of());

        List<CategoryResponse> response =
                categoryService.getAllCategories();

        assertNotNull(response);
        assertTrue(response.isEmpty());
    }

    // ==========================================
    // GET CATEGORY BY ID
    // ==========================================

    @Test
    void shouldGetCategoryByIdSuccessfully() {

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        CategoryResponse response =
                categoryService.getCategoryById(1L);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("Electronics", response.name());

        verify(categoryRepository).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenCategoryDoesNotExist() {

        when(categoryRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> categoryService.getCategoryById(99L)
        );
    }

    // ==========================================
    // UPDATE CATEGORY
    // ==========================================

    @Test
    void shouldUpdateCategorySuccessfully() {

        CategoryRequest updateRequest = new CategoryRequest(
                "Computers",
                "Computer accessories"
        );

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(categoryRepository.existsByNameIgnoreCase("Computers"))
                .thenReturn(false);

        when(categoryRepository.save(any(Category.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CategoryResponse response =
                categoryService.updateCategory(1L, updateRequest);

        assertNotNull(response);
        assertEquals("Computers", response.name());
        assertEquals("Computer accessories", response.description());

        verify(categoryRepository).save(category);
    }

    @Test
    void shouldThrowExceptionWhenUpdatingWithDuplicateName() {

        CategoryRequest updateRequest = new CategoryRequest(
                "Computers",
                "Computer accessories"
        );

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(categoryRepository.existsByNameIgnoreCase("Computers"))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> categoryService.updateCategory(1L, updateRequest)
        );

        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    void shouldAllowUpdatingWithoutChangingCategoryName() {

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(categoryRepository.save(any(Category.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CategoryResponse response =
                categoryService.updateCategory(1L, request);

        assertEquals("Electronics", response.name());

        verify(categoryRepository, never())
                .existsByNameIgnoreCase(anyString());

        verify(categoryRepository).save(category);
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonExistingCategory() {

        when(categoryRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> categoryService.updateCategory(99L, request)
        );

        verify(categoryRepository, never()).save(any(Category.class));
    }

    // ==========================================
    // DELETE CATEGORY
    // ==========================================

    @Test
    void shouldDeleteCategorySuccessfully() {

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(productRepository.existsByCategoryRelationId(1L))
                .thenReturn(false);

        categoryService.deleteCategory(1L);

        verify(categoryRepository).delete(category);
    }

    @Test
    void shouldThrowExceptionWhenDeletingCategoryWithProducts() {

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(productRepository.existsByCategoryRelationId(1L))
                .thenReturn(true);

        assertThrows(
                IllegalStateException.class,
                () -> categoryService.deleteCategory(1L)
        );

        verify(categoryRepository, never()).delete(any(Category.class));
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistingCategory() {

        when(categoryRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> categoryService.deleteCategory(99L)
        );

        verify(productRepository, never())
                .existsByCategoryRelationId(anyLong());

        verify(categoryRepository, never()).delete(any(Category.class));
    }
}
