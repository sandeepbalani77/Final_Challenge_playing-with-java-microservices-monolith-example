package com.targa.labs.myboutique.mapper;

import com.targa.labs.myboutique.domain.Review;
import com.targa.labs.myboutique.web.dto.ReviewDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ReviewMapper {

    ReviewDto toDto(Review review);
}
