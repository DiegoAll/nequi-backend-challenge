package com.diegoall.franchises.model.product;

import com.diegoall.franchises.model.branch.Branch;

import java.util.Objects;

/**
 * Producto con más stock de una sucursal, acompañado de la sucursal a la que pertenece. Es un modelo de
 * lectura: solo existe como respuesta de la consulta, no se persiste.
 */
public record TopStockProduct(Branch branch, Product product) {

    public TopStockProduct {
        Objects.requireNonNull(branch, "branch");
        Objects.requireNonNull(product, "product");
    }
}
