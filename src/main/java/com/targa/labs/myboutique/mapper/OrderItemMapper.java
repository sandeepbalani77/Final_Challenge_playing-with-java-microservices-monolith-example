package com.targa.labs.myboutique.mapper;

import com.targa.labs.myboutique.domain.OrderItem;
import com.targa.labs.myboutique.web.dto.OrderItemDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderItemMapper {

    @Mapping(source = "product.id", target = "productId")
    @Mapping(source = "order.id", target = "orderId")
    OrderItemDto toDto(OrderItem orderItem);
}
