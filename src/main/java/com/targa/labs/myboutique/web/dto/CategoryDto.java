package com.targa.labs.myboutique.web.dto;

import jakarta.validation.constraints.NotBlank;

public record CategoryDto(
        Long id,
        @NotBlank String name,
        @NotBlank String description,
        Integer products
) {
}
