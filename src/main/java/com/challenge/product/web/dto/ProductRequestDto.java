package com.challenge.product.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(description = "Request data to create or update a product")
public record ProductRequestDto(
        @NotBlank(message = "Product name cannot be blank")
        @Schema(description = "Name of the product", example = "Laptop")
        String name,

        @NotNull(message = "Price is required")
        @Positive(message = "Price must be greater than 0")
        @Min(value = 1, message = "Price must be at least 1")
        @Schema(description = "Price of the product", example = "1500.75")
        Double price
) {}