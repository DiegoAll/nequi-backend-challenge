package com.diegoall.franchises.model.branch.gateways;

import com.diegoall.franchises.model.branch.Branch;

import java.util.List;
import java.util.Optional;

/**
 * Puerto de persistencia de las sucursales.
 */
public interface BranchRepository {

    /**
     * Crea la sucursal solo si su franquicia existe.
     *
     * @throws com.diegoall.franchises.model.exception.ResourceNotFoundException si la franquicia no existe
     */
    Branch create(Branch branch);

    Optional<Branch> findById(String franchiseId, String branchId);

    /**
     * Todas las sucursales de una franquicia. Lista vacía si no tiene ninguna.
     */
    List<Branch> findByFranchise(String franchiseId);

    /**
     * Reemplaza el nombre de una sucursal existente.
     *
     * @throws com.diegoall.franchises.model.exception.ResourceNotFoundException si la sucursal no existe
     */
    Branch update(Branch branch);
}
