package com.diegoall.franchises.model.franchise;

import com.diegoall.franchises.model.common.Ids;
import com.diegoall.franchises.model.common.Names;

/**
 * Franquicia. Es inmutable: renombrar devuelve una instancia nueva.
 */
public record Franchise(String id, String name) {

    public Franchise {
        id = Ids.requireValid(id, "franchiseId");
        name = Names.normalize(name);
    }

    public static Franchise create(String name) {
        return new Franchise(Ids.newId(), name);
    }

    public Franchise rename(String newName) {
        return new Franchise(id, newName);
    }
}
