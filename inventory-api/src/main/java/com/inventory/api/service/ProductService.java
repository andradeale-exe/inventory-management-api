
package com.inventory.api.service;

import com.inventory.api.dto.ProductRequest;
import com.inventory.api.dto.ProductResponse;
import com.inventory.api.entity.Category;
import com.inventory.api.entity.Product;
import com.inventory.api.exception.DuplicateResourceException;
import com.inventory.api.exception.ResourceNotFoundException;
import com.inventory.api.repository.CategoryRepository;
import com.inventory.api.repository.ProductRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.inventory.api.specification.ProductSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.Set;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository) {

        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    public Page<ProductResponse> filterProducts(
            String name,
            Long categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Integer minStock,
            Integer maxStock,
            int page,
            int size,
            String sortBy,
            String direction
    ) {

        // Validar rangos
        if (minPrice != null && maxPrice != null
                && minPrice.compareTo(maxPrice) > 0) {
            throw new IllegalArgumentException(
                    "El precio mínimo no puede ser mayor que el precio máximo"
            );
        }

        if (minStock != null && maxStock != null
                && minStock > maxStock) {
            throw new IllegalArgumentException(
                    "El stock mínimo no puede ser mayor que el stock máximo"
            );
        }

        // Validar campos permitidos para ordenar
        Set<String> allowedSortFields = Set.of(
                "name", "price", "stock", "createdAt", "updatedAt"
        );

        if (!allowedSortFields.contains(sortBy)) {
            sortBy = "createdAt";
        }

        Sort.Direction sortDirection =
                "asc".equalsIgnoreCase(direction)
                        ? Sort.Direction.ASC
                        : Sort.Direction.DESC;

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, sortBy)
        );

        // Construir filtros dinámicos
        Specification<Product> specification =
                (root, query, criteriaBuilder) ->
                        criteriaBuilder.conjunction();

        specification = specification
                .and(ProductSpecification.hasName(name))
                .and(ProductSpecification.hasCategory(categoryId))
                .and(ProductSpecification.hasMinPrice(minPrice))
                .and(ProductSpecification.hasMaxPrice(maxPrice))
                .and(ProductSpecification.hasMinStock(minStock))
                .and(ProductSpecification.hasMaxStock(maxStock));
        // Consultar y convertir resultados
        return productRepository.findAll(specification, pageable)
                .map(this::mapToResponse);
    }


    // ==========================================
    // CREATE PRODUCT
    // ==========================================

    @Transactional
    public ProductResponse createProduct(ProductRequest request) {

        if (productRepository.existsBySku(request.sku())) {
            throw new DuplicateResourceException(
                    "Ya existe un producto con el SKU: " + request.sku()
            );
        }

        Category category = getCategoryOrThrow(request.categoryId());

        Product product = new Product();
        product.setName(request.name());
        product.setDescription(request.description());
        product.setSku(request.sku());
        product.setPrice(request.price());
        product.setStock(request.stock());

        product.setCategoryRelation(category);

        Product savedProduct = productRepository.save(product);

        return mapToResponse(savedProduct);
    }
    // ==========================================
    // GET ALL PRODUCTS
    // ==========================================

    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts() {

        return productRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ==========================================
    // GET PRODUCT BY ID
    // ==========================================

    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No se encontró el producto con ID: " + id
                        )
                );

        return mapToResponse(product);
    }

    // ==========================================
    // UPDATE PRODUCT
    // ==========================================

    @Transactional
    public ProductResponse updateProduct(
            Long id,
            ProductRequest request) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No se encontró el producto con ID: " + id
                        )
                );

        if (!product.getSku().equals(request.sku())
                && productRepository.existsBySku(request.sku())) {

            throw new DuplicateResourceException(
                    "Ya existe un producto con el SKU: " + request.sku()
            );
        }

        Category category = getCategoryOrThrow(request.categoryId());

        product.setName(request.name());
        product.setDescription(request.description());
        product.setSku(request.sku());
        product.setPrice(request.price());
        product.setStock(request.stock());

        // Actualizar relación con categoría
        product.setCategoryRelation(category);


        Product updatedProduct = productRepository.save(product);

        return mapToResponse(updatedProduct);
    }

    // ==========================================
    // DELETE PRODUCT
    // ==========================================

    @Transactional
    public void deleteProduct(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No se encontró el producto con ID: " + id
                        )
                );

        productRepository.delete(product);
    }

    // ==========================================
    // GET PRODUCTS BY CATEGORY
    // ==========================================

    @Transactional(readOnly = true)
    public List<ProductResponse> getProductsByCategory(Long categoryId) {

        getCategoryOrThrow(categoryId);

        return productRepository
                .findByCategoryRelationId(categoryId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ==========================================
    // SEARCH PRODUCTS BY NAME
    // ==========================================

    @Transactional(readOnly = true)
    public List<ProductResponse> searchProducts(String name) {

        return productRepository
                .findByNameContainingIgnoreCase(name)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ==========================================
    // GET PRODUCTS WITH PAGINATION
    // ==========================================

    @Transactional(readOnly = true)
    public Page<ProductResponse> getProductsPaginated(Pageable pageable) {

        return productRepository.findAll(pageable)
                .map(this::mapToResponse);
    }

    // ==========================================
    // GET CATEGORY OR THROW EXCEPTION
    // ==========================================

    private Category getCategoryOrThrow(Long categoryId) {

        return categoryRepository.findById(categoryId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No se encontró la categoría con ID: "
                                        + categoryId
                        )
                );
    }

    // ==========================================
    // MAP ENTITY TO RESPONSE DTO
    // ==========================================

    private ProductResponse mapToResponse(Product product) {

        Category category = product.getCategoryRelation();

        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getSku(),
                product.getPrice(),
                product.getStock(),
                category != null ? category.getId() : null,
                category != null ? category.getName() : null,
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}
