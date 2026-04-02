package com.targa.labs.myboutique.web.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record OrderItemDto(
        Long id,
        @NotNull @Min(1) Long quantity,
        @NotNull Long productId,
        @NotNull Long orderId
) {
}
