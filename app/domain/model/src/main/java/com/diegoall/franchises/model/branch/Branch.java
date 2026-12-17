package com.diegoall.franchises.model.branch;

import com.diegoall.franchises.model.common.Ids;
import com.diegoall.franchises.model.common.Names;

/**
 * Sucursal de una franquicia. Inmutable: renombrar devuelve una instancia nueva.
 */
public record Branch(String id, String franchiseId, String name) {

    public Branch {
        id = Ids.requireValid(id, "branchId");
        franchiseId = Ids.requireValid(franchiseId, "franchiseId");
        name = Names.normalize(name);
    }

    public static Branch create(String franchiseId, String name) {
        return new Branch(Ids.newId(), franchiseId, name);
    }

    public Branch rename(String newName) {
        return new Branch(id, franchiseId, newName);
    }
}
