package com.diegoall.franchises.api.dto;

import com.diegoall.franchises.model.product.Product;

public record ProductResponse(String id, String branchId, String name, int stock) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(product.id(), product.branchId(), product.name(), product.stock());
    }
}
