package com.diegoall.franchises.usecase.product;

import com.diegoall.franchises.model.common.Ids;
import com.diegoall.franchises.model.common.Names;
import com.diegoall.franchises.model.common.Stock;
import com.diegoall.franchises.model.exception.ResourceNotFoundException;
import com.diegoall.franchises.model.product.Product;
import com.diegoall.franchises.model.product.gateways.ProductRepository;

public class ProductUseCase {

    private final ProductRepository productRepository;

    public ProductUseCase(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Product create(String franchiseId, String branchId, String name, Integer stock) {
        return productRepository.create(Product.create(franchiseId, branchId, name, stock));
    }

    public Product rename(String franchiseId, String branchId, String productId, String name) {
        String newName = Names.normalize(name);
        return productRepository.update(find(franchiseId, branchId, productId).rename(newName));
    }

    /**
     * El stock recibido reemplaza al actual (no es un incremento) y nunca puede ser negativo.
     */
    public Product updateStock(String franchiseId, String branchId, String productId, Integer stock) {
        int newStock = Stock.requireValid(stock);
        return productRepository.update(find(franchiseId, branchId, productId).withStock(newStock));
    }

    public void delete(String franchiseId, String branchId, String productId) {
        productRepository.delete(
                Ids.requireValid(franchiseId, "franchiseId"),
                Ids.requireValid(branchId, "branchId"),
                Ids.requireValid(productId, "productId"));
    }

    private Product find(String franchiseId, String branchId, String productId) {
        return productRepository.findById(
                        Ids.requireValid(franchiseId, "franchiseId"),
                        Ids.requireValid(branchId, "branchId"),
                        Ids.requireValid(productId, "productId"))
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
    }
}
