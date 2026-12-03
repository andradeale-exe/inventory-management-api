package com.inventory.api.controller;

import com.inventory.api.dto.StockMovementRequest;
import com.inventory.api.dto.StockMovementResponse;
import com.inventory.api.service.StockMovementService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stock-movements")
public class StockMovementController {

    private final StockMovementService stockMovementService;

    public StockMovementController(StockMovementService stockMovementService) {
        this.stockMovementService = stockMovementService;
    }

    @PostMapping
    public ResponseEntity<StockMovementResponse> registerMovement(
            @Valid @RequestBody StockMovementRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(stockMovementService.registerMovement(request));
    }

    @GetMapping
    public ResponseEntity<List<StockMovementResponse>> getAllMovements() {
        return ResponseEntity.ok(stockMovementService.getAllMovements());
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<List<StockMovementResponse>> getMovementsByProduct(
            @PathVariable Long productId) {

        return ResponseEntity.ok(
                stockMovementService.getMovementsByProduct(productId)
        );
    }
}