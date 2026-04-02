package com.targa.labs.myboutique.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.Set;

public record ProductDto(
        Long id,
        @NotBlank String name,
        @NotBlank String description,
        @NotNull BigDecimal price,
        @NotNull String status,
        Integer salesCounter,
        Set<ReviewDto> reviews,
        @NotNull Long categoryId
) {
}
