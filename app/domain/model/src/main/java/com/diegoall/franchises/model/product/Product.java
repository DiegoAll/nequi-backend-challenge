package com.diegoall.franchises.model.product;

import com.diegoall.franchises.model.common.Ids;
import com.diegoall.franchises.model.common.Names;
import com.diegoall.franchises.model.common.Stock;

/**
 * Producto ofertado en una sucursal. Guarda también el id de la franquicia porque toda la jerarquía
 * vive bajo la misma partición. Inmutable.
 */
public record Product(String id, String franchiseId, String branchId, String name, int stock) {

    public Product {
        id = Ids.requireValid(id, "productId");
        franchiseId = Ids.requireValid(franchiseId, "franchiseId");
        branchId = Ids.requireValid(branchId, "branchId");
        name = Names.normalize(name);
        stock = Stock.requireValid(stock);
    }

    public static Product create(String franchiseId, String branchId, String name, Integer stock) {
        return new Product(Ids.newId(), franchiseId, branchId, name, Stock.requireValid(stock));
    }

    public Product rename(String newName) {
        return new Product(id, franchiseId, branchId, newName, stock);
    }

    public Product withStock(Integer newStock) {
        return new Product(id, franchiseId, branchId, name, Stock.requireValid(newStock));
    }
}
