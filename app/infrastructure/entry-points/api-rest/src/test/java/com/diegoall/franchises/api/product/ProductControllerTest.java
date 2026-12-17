package com.diegoall.franchises.api.product;

import com.diegoall.franchises.api.ControllerTestSupport;
import com.diegoall.franchises.model.exception.ResourceNotFoundException;
import com.diegoall.franchises.model.product.Product;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProductControllerTest extends ControllerTestSupport {

    private static final String FRANCHISE_ID = UUID.randomUUID().toString();
    private static final String BRANCH_ID = UUID.randomUUID().toString();
    private static final String PRODUCTS = "/api/v1/franchises/{franchiseId}/branches/{branchId}/products";

    @Test
    void createReturns201WithTheProduct() {
        Product product = Product.create(FRANCHISE_ID, BRANCH_ID, "Espresso", 25);
        when(productUseCase.create(FRANCHISE_ID, BRANCH_ID, "Espresso", 25)).thenReturn(product);

        client.post()
                .uri(PRODUCTS, FRANCHISE_ID, BRANCH_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"name\":\"Espresso\",\"stock\":25}")
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.branchId").isEqualTo(BRANCH_ID)
                .jsonPath("$.stock").isEqualTo(25);
    }

    @Test
    void createWithNegativeStockReturns400() {
        client.post()
                .uri(PRODUCTS, FRANCHISE_ID, BRANCH_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"name\":\"Espresso\",\"stock\":-1}")
                .exchange()
                .expectStatus().isBadRequest();

        verify(productUseCase, never()).create(anyString(), anyString(), anyString(), anyInt());
    }

    @Test
    void renameReturns200() {
        Product product = Product.create(FRANCHISE_ID, BRANCH_ID, "Decaf", 25);
        when(productUseCase.rename(FRANCHISE_ID, BRANCH_ID, product.id(), "Decaf")).thenReturn(product);

        client.patch()
                .uri(PRODUCTS + "/{productId}", FRANCHISE_ID, BRANCH_ID, product.id())
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"name\":\"Decaf\"}")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.name").isEqualTo("Decaf");
    }

    @Test
    void updateStockReturns200WithTheNewStock() {
        Product product = Product.create(FRANCHISE_ID, BRANCH_ID, "Espresso", 40);
        when(productUseCase.updateStock(FRANCHISE_ID, BRANCH_ID, product.id(), 40)).thenReturn(product);

        client.patch()
                .uri(PRODUCTS + "/{productId}/stock", FRANCHISE_ID, BRANCH_ID, product.id())
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"stock\":40}")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.stock").isEqualTo(40);
    }

    @Test
    void updateStockWithNegativeValueReturns400() {
        client.patch()
                .uri(PRODUCTS + "/{productId}/stock", FRANCHISE_ID, BRANCH_ID, UUID.randomUUID().toString())
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"stock\":-5}")
                .exchange()
                .expectStatus().isBadRequest();

        verify(productUseCase, never()).updateStock(anyString(), anyString(), anyString(), anyInt());
    }

    @Test
    void updateStockOfAMissingProductReturns404() {
        String productId = UUID.randomUUID().toString();
        when(productUseCase.updateStock(eq(FRANCHISE_ID), eq(BRANCH_ID), eq(productId), anyInt()))
                .thenThrow(new ResourceNotFoundException("Product not found"));

        client.patch()
                .uri(PRODUCTS + "/{productId}/stock", FRANCHISE_ID, BRANCH_ID, productId)
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"stock\":40}")
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void deleteReturns204() {
        String productId = UUID.randomUUID().toString();

        client.delete()
                .uri(PRODUCTS + "/{productId}", FRANCHISE_ID, BRANCH_ID, productId)
                .exchange()
                .expectStatus().isNoContent();

        verify(productUseCase).delete(FRANCHISE_ID, BRANCH_ID, productId);
    }

    @Test
    void deleteOfAMissingProductReturns404() {
        String productId = UUID.randomUUID().toString();
        doThrow(new ResourceNotFoundException("Product not found"))
                .when(productUseCase).delete(eq(FRANCHISE_ID), eq(BRANCH_ID), eq(productId));

        client.delete()
                .uri(PRODUCTS + "/{productId}", FRANCHISE_ID, BRANCH_ID, productId)
                .exchange()
                .expectStatus().isNotFound();
    }
}
