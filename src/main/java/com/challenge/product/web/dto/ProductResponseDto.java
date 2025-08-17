package com.challenge.product.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Response data of a product")
public record ProductResponseDto(
        @Schema(description = "ID of the product", example = "1")
        String id,

        @Schema(description = "Name of the product", example = "Laptop")
        String name,

        @Schema(description = "Price of the product", example = "1500.75")
        Double price
) {}