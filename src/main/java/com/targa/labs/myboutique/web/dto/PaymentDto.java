package com.targa.labs.myboutique.web.dto;

import jakarta.validation.constraints.NotNull;

public record PaymentDto(
        Long id,
        String paypalPaymentId,
        @NotNull String status,
        @NotNull Long orderId
) {
}
