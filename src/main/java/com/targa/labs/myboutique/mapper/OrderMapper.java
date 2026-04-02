package com.targa.labs.myboutique.mapper;

import com.targa.labs.myboutique.domain.Order;
import com.targa.labs.myboutique.web.dto.OrderDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {OrderItemMapper.class, AddressMapper.class})
public interface OrderMapper {

    @Mapping(target = "status", expression = "java(order.getStatus().name())")
    @Mapping(source = "payment.id", target = "paymentId")
    @Mapping(source = "shipmentAddress", target = "shipmentAddress")
    OrderDto toDto(Order order);
}
