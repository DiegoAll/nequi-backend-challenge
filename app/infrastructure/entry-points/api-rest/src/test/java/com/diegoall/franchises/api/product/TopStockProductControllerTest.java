package com.diegoall.franchises.api.product;

import com.diegoall.franchises.api.ControllerTestSupport;
import com.diegoall.franchises.model.branch.Branch;
import com.diegoall.franchises.model.exception.InvalidDataException;
import com.diegoall.franchises.model.exception.ResourceNotFoundException;
import com.diegoall.franchises.model.product.Product;
import com.diegoall.franchises.model.product.TopStockProduct;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.when;

class TopStockProductControllerTest extends ControllerTestSupport {

    private static final String FRANCHISE_ID = UUID.randomUUID().toString();
    private static final String URI = "/api/v1/franchises/{franchiseId}/top-stock-products";

    @Test
    void returnsOneProductPerBranchWithTheBranchName() {
        Branch branch = Branch.create(FRANCHISE_ID, "Downtown");
        Product product = Product.create(FRANCHISE_ID, branch.id(), "Espresso", 40);
        when(topStockProductUseCase.findByFranchise(FRANCHISE_ID))
                .thenReturn(List.of(new TopStockProduct(branch, product)));

        client.get()
                .uri(URI, FRANCHISE_ID)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(1)
                .jsonPath("$[0].branchId").isEqualTo(branch.id())
                .jsonPath("$[0].branchName").isEqualTo("Downtown")
                .jsonPath("$[0].productId").isEqualTo(product.id())
                .jsonPath("$[0].productName").isEqualTo("Espresso")
                .jsonPath("$[0].stock").isEqualTo(40);
    }

    @Test
    void aFranchiseWithoutProductsReturnsAnEmptyArray() {
        when(topStockProductUseCase.findByFranchise(FRANCHISE_ID)).thenReturn(List.of());

        client.get()
                .uri(URI, FRANCHISE_ID)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(0);
    }

    @Test
    void aMissingFranchiseReturns404ProblemDetail() {
        when(topStockProductUseCase.findByFranchise(FRANCHISE_ID))
                .thenThrow(new ResourceNotFoundException("Franchise not found"));

        client.get()
                .uri(URI, FRANCHISE_ID)
                .exchange()
                .expectStatus().isNotFound()
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.detail").isEqualTo("Franchise not found");
    }

    @Test
    void anInvalidFranchiseIdReturns400ProblemDetail() {
        when(topStockProductUseCase.findByFranchise("not-a-uuid"))
                .thenThrow(new InvalidDataException("franchiseId must be a valid UUID"));

        client.get()
                .uri(URI, "not-a-uuid")
                .exchange()
                .expectStatus().isBadRequest()
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON);
    }
}
