package com.inventory.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductRequest(

        @NotBlank(message = "Name is required")
        @Size(max = 100)
        String name,

        @NotBlank(message = "Description is required")
        @Size(max = 500)
        String description,

        @NotBlank(message = "SKU is required")
        @Size(max = 50)
        String sku,

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.01")
        BigDecimal price,

        @NotNull(message = "Stock is required")
        @Min(0)
        Integer stock,

        @NotBlank(message = "Category is required")
        String category

) {
}