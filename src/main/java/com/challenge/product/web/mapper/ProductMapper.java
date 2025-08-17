package com.challenge.product.web.mapper;

import com.challenge.product.domain.entity.Product;
import com.challenge.product.web.dto.ProductRequestDto;
import com.challenge.product.web.dto.ProductResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    @Mapping(target = "id", ignore = true)
    Product toEntity(ProductRequestDto dto);

    ProductResponseDto toResponseDto(Product product);
}