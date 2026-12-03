package com.inventory.api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductResponse(

        Long id,
        String name,
        String description,
        String sku,
        BigDecimal price,
        Integer stock,
        String category,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {
}