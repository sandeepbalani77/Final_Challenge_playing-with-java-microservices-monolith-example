package com.targa.labs.myboutique.mapper;

import com.targa.labs.myboutique.domain.Category;
import com.targa.labs.myboutique.web.dto.CategoryDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    @Mapping(target = "products", expression = "java(category.getProducts() != null ? category.getProducts().size() : 0)")
    CategoryDto toDto(Category category);
}
