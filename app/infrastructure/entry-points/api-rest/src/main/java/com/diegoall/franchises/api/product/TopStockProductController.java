package com.diegoall.franchises.api.product;

import com.diegoall.franchises.api.dto.TopStockProductResponse;
import com.diegoall.franchises.usecase.product.TopStockProductUseCase;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class TopStockProductController {

    private final TopStockProductUseCase topStockProductUseCase;

    public TopStockProductController(TopStockProductUseCase topStockProductUseCase) {
        this.topStockProductUseCase = topStockProductUseCase;
    }

    @GetMapping(path = "/api/v1/franchises/{franchiseId}/top-stock-products", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<TopStockProductResponse> findByFranchise(@PathVariable("franchiseId") String franchiseId) {
        return topStockProductUseCase.findByFranchise(franchiseId).stream()
                .map(TopStockProductResponse::from)
                .toList();
    }
}
