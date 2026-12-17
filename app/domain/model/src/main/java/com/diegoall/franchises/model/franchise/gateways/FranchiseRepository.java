package com.diegoall.franchises.model.franchise.gateways;

import com.diegoall.franchises.model.franchise.Franchise;

import java.util.Optional;

/**
 * Puerto de persistencia de las franquicias. La implementación vive en la capa de infraestructura.
 */
public interface FranchiseRepository {

    Franchise create(Franchise franchise);

    Optional<Franchise> findById(String franchiseId);

    /**
     * Reemplaza el nombre de una franquicia existente.
     *
     * @throws com.diegoall.franchises.model.exception.ResourceNotFoundException si la franquicia no existe
     */
    Franchise update(Franchise franchise);
}
