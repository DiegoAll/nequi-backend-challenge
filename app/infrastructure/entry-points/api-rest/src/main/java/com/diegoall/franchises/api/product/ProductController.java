package com.diegoall.franchises.api.product;

import com.diegoall.franchises.api.dto.CreateProductRequest;
import com.diegoall.franchises.api.dto.NameRequest;
import com.diegoall.franchises.api.dto.ProductResponse;
import com.diegoall.franchises.api.dto.StockRequest;
import com.diegoall.franchises.model.product.Product;
import com.diegoall.franchises.usecase.product.ProductUseCase;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping(value = "/api/v1/franchises/{franchiseId}/branches/{branchId}/products",
        produces = MediaType.APPLICATION_JSON_VALUE)
public class ProductController {

    private final ProductUseCase productUseCase;

    public ProductController(ProductUseCase productUseCase) {
        this.productUseCase = productUseCase;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ProductResponse> create(@PathVariable("franchiseId") String franchiseId,
                                                  @PathVariable("branchId") String branchId,
                                                  @Valid @RequestBody CreateProductRequest request) {
        Product product = productUseCase.create(franchiseId, branchId, request.name(), request.stock());
        URI location = URI.create("/api/v1/franchises/" + franchiseId + "/branches/" + branchId
                + "/products/" + product.id());
        return ResponseEntity.created(location).body(ProductResponse.from(product));
    }

    @PatchMapping(path = "/{productId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ProductResponse rename(@PathVariable("franchiseId") String franchiseId,
                                  @PathVariable("branchId") String branchId,
                                  @PathVariable("productId") String productId,
                                  @Valid @RequestBody NameRequest request) {
        return ProductResponse.from(productUseCase.rename(franchiseId, branchId, productId, request.name()));
    }

    @PatchMapping(path = "/{productId}/stock", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ProductResponse updateStock(@PathVariable("franchiseId") String franchiseId,
                                       @PathVariable("branchId") String branchId,
                                       @PathVariable("productId") String productId,
                                       @Valid @RequestBody StockRequest request) {
        return ProductResponse.from(productUseCase.updateStock(franchiseId, branchId, productId, request.stock()));
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> delete(@PathVariable("franchiseId") String franchiseId,
                                       @PathVariable("branchId") String branchId,
                                       @PathVariable("productId") String productId) {
        productUseCase.delete(franchiseId, branchId, productId);
        return ResponseEntity.noContent().build();
    }
}
