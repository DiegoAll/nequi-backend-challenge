package com.diegoall.franchises.api.dto;

import com.diegoall.franchises.model.product.TopStockProduct;

public record TopStockProductResponse(String branchId, String branchName, String productId, String productName,
                                      int stock) {

    public static TopStockProductResponse from(TopStockProduct top) {
        return new TopStockProductResponse(
                top.branch().id(),
                top.branch().name(),
                top.product().id(),
                top.product().name(),
                top.product().stock());
    }
}
