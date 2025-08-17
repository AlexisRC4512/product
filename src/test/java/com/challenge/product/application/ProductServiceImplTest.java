package com.challenge.product.application;

import com.challenge.product.application.impl.ProductServiceImpl;
import com.challenge.product.domain.entity.Product;
import com.challenge.product.domain.exception.ProductNotFoundException;
import com.challenge.product.web.dto.ProductRequestDto;
import com.challenge.product.web.dto.ProductResponseDto;
import com.challenge.product.web.mapper.ProductMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductMapper productMapper;

    @InjectMocks
    private ProductServiceImpl productService;

    private ProductRequestDto requestDto;
    private Product product;
    private ProductResponseDto responseDto;

    @BeforeEach
    void setup() {
        requestDto = new ProductRequestDto("Laptop", 23.9);
        product = new Product("1", "Laptop", 23.9);
        responseDto = new ProductResponseDto("1", "Laptop", 23.9);
    }

    @Test
    void createSuccess() {
        when(productMapper.toEntity(requestDto)).thenReturn(new Product(null, "Laptop", 23.9));
        when(productMapper.toResponseDto(any())).thenReturn(responseDto);

        Mono<ProductResponseDto> result = productService.create(requestDto);

        StepVerifier.create(result)
                .expectNextMatches(p -> p.equals(responseDto))
                .verifyComplete();

        verify(productMapper).toEntity(requestDto);
        verify(productMapper).toResponseDto(any());
    }

    @Test
    void findAllSuccess() {
        when(productMapper.toEntity(any())).thenAnswer(invocation -> {
            ProductRequestDto dto = invocation.getArgument(0);
            return new Product(null, dto.name(), dto.price());
        });
        when(productMapper.toResponseDto(any())).thenAnswer(invocation -> {
            Product p = invocation.getArgument(0);
            return new ProductResponseDto("1", p.getName(), p.getPrice());
        });
        productService.create(requestDto).block();

        Flux<ProductResponseDto> result = productService.findAll();

        StepVerifier.create(result)
                .expectNextMatches(p -> p.name().equals(requestDto.name()) &&
                        p.price().equals(requestDto.price()))
                .verifyComplete();
    }

    @Test
    void findByIdSuccess() {
        when(productMapper.toEntity(requestDto))
                .thenReturn(new Product(null, requestDto.name(), requestDto.price()));
        when(productMapper.toResponseDto(any())).thenReturn(responseDto);
        productService.create(requestDto).block();
        Mono<ProductResponseDto> result = productService.findById("1");
        StepVerifier.create(result)
                .expectNextMatches(p -> p.equals(responseDto))
                .verifyComplete();
    }

    @Test
    void findByIdErrorNotFound() {
        Mono<ProductResponseDto> result = productService.findById("999L");

        StepVerifier.create(result)
                .expectErrorMatches(ex -> ex instanceof ProductNotFoundException &&
                        ex.getMessage().equals("Product not found with id: 999L"))
                .verify();
    }

    @Test
    void updateSuccess() {
        when(productMapper.toEntity(any())).thenAnswer(invocation -> {
            ProductRequestDto dto = invocation.getArgument(0);
            return new Product(null, dto.name(), dto.price());
        });
        when(productMapper.toResponseDto(any())).thenAnswer(invocation -> {
            Product p = invocation.getArgument(0);
            return new ProductResponseDto("1", p.getName(), p.getPrice());
        });
        productService.create(requestDto).block();
        ProductRequestDto updatedRequest = new ProductRequestDto("Laptop Pro", 29.9);
        Mono<ProductResponseDto> result = productService.update("1", updatedRequest);

        StepVerifier.create(result)
                .expectNextMatches(p -> p.name().equals("Laptop Pro") && p.price().equals(29.9))
                .verifyComplete();
    }

    @Test
    void deleteSuccess() {
        when(productMapper.toEntity(any())).thenAnswer(invocation -> {
            ProductRequestDto dto = invocation.getArgument(0);
            return new Product(null, dto.name(), dto.price());
        });
        when(productMapper.toResponseDto(any())).thenAnswer(invocation -> {
            Product p = invocation.getArgument(0);
            return new ProductResponseDto("1", p.getName(), p.getPrice());
        });
        productService.create(requestDto).block();
        Mono<Void> result = productService.delete("1");

        StepVerifier.create(result)
                .verifyComplete();
    }

    @Test
    void deleteErrorNotFound() {
        Mono<Void> result = productService.delete("999L");

        StepVerifier.create(result)
                .expectErrorMatches(ex -> ex instanceof RuntimeException &&
                        ex.getMessage().equals("Product not found for delete"))
                .verify();
    }
}
