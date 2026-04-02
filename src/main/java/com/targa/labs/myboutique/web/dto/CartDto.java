package com.targa.labs.myboutique.web.dto;

import jakarta.validation.constraints.NotNull;

public record CartDto(
        Long id,
        @NotNull Long customerId,
        @NotNull String status
) {
}
