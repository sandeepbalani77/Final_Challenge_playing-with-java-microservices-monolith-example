package com.targa.labs.myboutique.web.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ReviewDto(
        Long id,
        @NotBlank String title,
        @NotBlank String description,
        @NotNull @Min(0) Long rating
) {
}
