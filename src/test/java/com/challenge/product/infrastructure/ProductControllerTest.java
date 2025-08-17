package com.challenge.product.infrastructure;

import com.challenge.product.application.ProductService;
import com.challenge.product.web.dto.ProductRequestDto;
import com.challenge.product.web.dto.ProductResponseDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductControllerTest {

    private WebTestClient webTestClient;

    @Mock
    private ProductService productService;

    private ProductController productController;

    private ProductRequestDto requestDto;
    private ProductResponseDto responseDto;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        productController = new ProductController(productService);
        webTestClient = WebTestClient.bindToController(productController).build();

        requestDto = new ProductRequestDto("Laptop", 23.9);
        responseDto = new ProductResponseDto("1", "Laptop", 23.9);
    }

    @Test
    void createProductSuccess() {
        when(productService.create(requestDto)).thenReturn(Mono.just(responseDto));

        webTestClient.post()
                .uri("/products/v1")
                .bodyValue(requestDto)
                .exchange()
                .expectStatus().isOk()
                .expectBody(ProductResponseDto.class)
                .value(res -> {
                    assertEquals(responseDto.id(), res.id());
                    assertEquals(responseDto.name(), res.name());
                    assertEquals(responseDto.price(), res.price());
                });
    }

    @Test
    void findAllProductsSuccess() {
        when(productService.findAll()).thenReturn(Flux.just(responseDto));

        webTestClient.get()
                .uri("/products/v1")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(ProductResponseDto.class)
                .hasSize(1)
                .value(list -> assertEquals(responseDto.name(), list.get(0).name()));
    }

    @Test
    void findByIdSuccess() {
        when(productService.findById("1")).thenReturn(Mono.just(responseDto));

        webTestClient.get()
                .uri("/products/v1/{id}", "1")
                .exchange()
                .expectStatus().isOk()
                .expectBody(ProductResponseDto.class)
                .value(res -> assertEquals("Laptop", res.name()));
    }

    @Test
    void updateProductSuccess() {
        ProductRequestDto updatedRequest = new ProductRequestDto("Laptop Pro", 29.9);
        ProductResponseDto updatedResponse = new ProductResponseDto("1", "Laptop Pro", 29.9);

        when(productService.update("1", updatedRequest)).thenReturn(Mono.just(updatedResponse));

        webTestClient.put()
                .uri("/products/v1/{id}", "1")
                .bodyValue(updatedRequest)
                .exchange()
                .expectStatus().isOk()
                .expectBody(ProductResponseDto.class)
                .value(res -> assertEquals("Laptop Pro", res.name()));
    }

    @Test
    void deleteProductSuccess() {
        when(productService.delete("1")).thenReturn(Mono.empty());

        webTestClient.delete()
                .uri("/products/v1/{id}", "1")
                .exchange()
                .expectStatus().isOk()
                .expectBody().isEmpty();
    }

}