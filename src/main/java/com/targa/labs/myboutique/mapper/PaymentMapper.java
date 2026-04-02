package com.targa.labs.myboutique.mapper;

import com.targa.labs.myboutique.domain.Payment;
import com.targa.labs.myboutique.web.dto.PaymentDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PaymentMapper {

    @Mapping(source = "order.id", target = "orderId")
    @Mapping(target = "status", expression = "java(payment.getStatus().name())")
    PaymentDto toDto(Payment payment);
}
