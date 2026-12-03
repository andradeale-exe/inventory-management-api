package com.inventory.api.dto;

import com.inventory.api.entity.MovementType;

import java.time.LocalDateTime;

public record StockMovementResponse(

        Long id,
        Long productId,
        String productName,
        String sku,
        MovementType type,
        Integer quantity,
        String reason,
        LocalDateTime movementDate

) {
}