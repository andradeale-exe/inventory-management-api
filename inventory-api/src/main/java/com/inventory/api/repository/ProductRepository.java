
package com.inventory.api.repository;

import com.inventory.api.entity.Product;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.inventory.api.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;


import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends
        JpaRepository<Product, Long>,
        JpaSpecificationExecutor<Product> {

    // Búsqueda por SKU
    Optional<Product> findBySku(String sku);

    boolean existsBySku(String sku);

    // Búsqueda por nombre
    List<Product> findByNameContainingIgnoreCase(String name);

    // Búsqueda por stock
    List<Product> findByStockLessThan(Integer stock);

    // Búsqueda por categoría relacionada
    List<Product> findByCategoryRelationId(Long categoryId);

    Page<Product> findByCategoryRelationId(
            Long categoryId,
            Pageable pageable
    );

    // Comprobar si una categoría tiene productos asociados
    boolean existsByCategoryRelationId(Long categoryId);

    // Bloqueo de producto para movimientos de inventario
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Product p WHERE p.id = :id")
    Optional<Product> findByIdForUpdate(@Param("id") Long id);

}
