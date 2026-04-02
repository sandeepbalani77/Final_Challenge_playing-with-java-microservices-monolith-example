package com.targa.labs.myboutique.mapper;

import com.targa.labs.myboutique.domain.Cart;
import com.targa.labs.myboutique.web.dto.CartDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CartMapper {

    @Mapping(source = "customer.id", target = "customerId")
    @Mapping(target = "status", expression = "java(cart.getStatus().name())")
    CartDto toDto(Cart cart);
}
