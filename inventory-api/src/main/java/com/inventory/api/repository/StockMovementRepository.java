package com.inventory.api.repository;

import com.inventory.api.entity.StockMovement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockMovementRepository
        extends JpaRepository<StockMovement, Long> {

    List<StockMovement> findByProductIdOrderByMovementDateDesc(
            Long productId
    );

    List<StockMovement> findAllByOrderByMovementDateDesc();
}