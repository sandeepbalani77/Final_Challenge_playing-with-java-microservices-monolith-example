package com.targa.labs.myboutique.web.dto;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.Set;

public record OrderDto(
        Long id,
        @NotNull BigDecimal totalPrice,
        @NotNull String status,
        ZonedDateTime shipped,
        Long paymentId,
        AddressDto shipmentAddress,
        Set<OrderItemDto> orderItems
) {
}
