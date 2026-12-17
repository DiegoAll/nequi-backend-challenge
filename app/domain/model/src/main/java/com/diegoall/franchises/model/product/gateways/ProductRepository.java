package com.diegoall.franchises.model.product.gateways;

import com.diegoall.franchises.model.product.Product;

import java.util.Optional;

/**
 * Puerto de persistencia de los productos.
 */
public interface ProductRepository {

    /**
     * Crea el producto solo si su sucursal existe.
     *
     * @throws com.diegoall.franchises.model.exception.ResourceNotFoundException si la sucursal no existe
     */
    Product create(Product product);

    Optional<Product> findById(String franchiseId, String branchId, String productId);

    /**
     * Reemplaza los datos de un producto existente.
     *
     * @throws com.diegoall.franchises.model.exception.ResourceNotFoundException si el producto no existe
     */
    Product update(Product product);

    /**
     * @throws com.diegoall.franchises.model.exception.ResourceNotFoundException si el producto no existe
     */
    void delete(String franchiseId, String branchId, String productId);
}
