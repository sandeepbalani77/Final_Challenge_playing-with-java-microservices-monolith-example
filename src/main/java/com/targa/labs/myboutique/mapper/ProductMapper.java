package com.targa.labs.myboutique.mapper;

import com.targa.labs.myboutique.domain.Product;
import com.targa.labs.myboutique.web.dto.ProductDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {ReviewMapper.class})
public interface ProductMapper {

    @Mapping(target = "status", expression = "java(product.getStatus().name())")
    @Mapping(source = "category.id", target = "categoryId")
    ProductDto toDto(Product product);
}
