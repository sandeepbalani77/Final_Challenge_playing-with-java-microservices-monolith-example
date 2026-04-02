package com.targa.labs.myboutique.web.dto;

import jakarta.validation.constraints.Size;

public record AddressDto(
        String address1,
        String address2,
        String city,
        @Size(max = 10) String postcode,
        @Size(max = 2) String country
) {
}
