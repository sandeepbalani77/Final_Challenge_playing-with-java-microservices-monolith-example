package com.targa.labs.myboutique.mapper;

import com.targa.labs.myboutique.domain.Customer;
import com.targa.labs.myboutique.web.dto.CustomerDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CustomerMapper {

    CustomerDto toDto(Customer customer);
}
