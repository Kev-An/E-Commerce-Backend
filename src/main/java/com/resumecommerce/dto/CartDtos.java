package com.resumecommerce.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public final class CartDtos {
    private CartDtos() {
    }

    public record AddCartItemRequest(
            @NotNull UUID productId,
            @Min(1) int quantity
    ) {
    }

    public record CartResponse(List<CartItemResponse> items, BigDecimal total) {
    }

    public record CartItemResponse(
            UUID productId,
            String sku,
            String productName,
            BigDecimal unitPrice,
            int quantity,
            BigDecimal lineTotal
    ) {
    }
}
