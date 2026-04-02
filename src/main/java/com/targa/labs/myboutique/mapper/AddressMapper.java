package com.targa.labs.myboutique.mapper;

import com.targa.labs.myboutique.domain.Address;
import com.targa.labs.myboutique.web.dto.AddressDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AddressMapper {

    AddressDto toDto(Address address);

    Address toEntity(AddressDto addressDto);
}
