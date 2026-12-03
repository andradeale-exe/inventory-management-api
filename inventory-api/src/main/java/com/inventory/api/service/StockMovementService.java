package com.inventory.api.service;

import com.inventory.api.dto.StockMovementRequest;
import com.inventory.api.dto.StockMovementResponse;

import com.inventory.api.entity.MovementType;
import com.inventory.api.entity.Product;
import com.inventory.api.entity.StockMovement;

import com.inventory.api.exception.InsufficientStockException;
import com.inventory.api.exception.ResourceNotFoundException;

import com.inventory.api.repository.ProductRepository;
import com.inventory.api.repository.StockMovementRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class StockMovementService {

    private final ProductRepository productRepository;
    private final StockMovementRepository movementRepository;

    public StockMovementService(
            ProductRepository productRepository,
            StockMovementRepository movementRepository) {

        this.productRepository = productRepository;
        this.movementRepository = movementRepository;
    }

    public StockMovementResponse registerMovement(
            StockMovementRequest request) {

        Product product = productRepository
                .findByIdForUpdate(request.productId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product not found with ID: "
                                        + request.productId()
                        )
                );

        if (request.type() == MovementType.IN) {

            product.setStock(
                    product.getStock() + request.quantity()
            );

        } else if (request.type() == MovementType.OUT) {

            if (product.getStock() < request.quantity()) {
                throw new InsufficientStockException(
                        "Insufficient stock. Available: "
                                + product.getStock()
                );
            }

            product.setStock(
                    product.getStock() - request.quantity()
            );
        }

        StockMovement movement = new StockMovement();

        movement.setProduct(product);
        movement.setType(request.type());
        movement.setQuantity(request.quantity());
        movement.setReason(request.reason());

        Product updatedProduct = productRepository.save(product);

        StockMovement savedMovement =
                movementRepository.save(movement);

        return mapToResponse(savedMovement, updatedProduct);
    }

    @Transactional(readOnly = true)
    public List<StockMovementResponse> getAllMovements() {

        return movementRepository
                .findAllByOrderByMovementDateDesc()
                .stream()
                .map(movement -> mapToResponse(
                        movement,
                        movement.getProduct()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<StockMovementResponse> getMovementsByProduct(
            Long productId) {

        if (!productRepository.existsById(productId)) {
            throw new ResourceNotFoundException(
                    "Product not found with ID: " + productId
            );
        }

        return movementRepository
                .findByProductIdOrderByMovementDateDesc(productId)
                .stream()
                .map(movement -> mapToResponse(
                        movement,
                        movement.getProduct()
                ))
                .toList();
    }

    private StockMovementResponse mapToResponse(
            StockMovement movement,
            Product product) {

        return new StockMovementResponse(
                movement.getId(),
                product.getId(),
                product.getName(),
                product.getSku(),
                movement.getType(),
                movement.getQuantity(),
                movement.getReason(),
                movement.getMovementDate()
        );
    }
}