package com.diegoall.franchises.usecase.franchise;

import com.diegoall.franchises.model.common.Ids;
import com.diegoall.franchises.model.common.Names;
import com.diegoall.franchises.model.exception.ResourceNotFoundException;
import com.diegoall.franchises.model.franchise.Franchise;
import com.diegoall.franchises.model.franchise.gateways.FranchiseRepository;

public class FranchiseUseCase {

    private final FranchiseRepository franchiseRepository;

    public FranchiseUseCase(FranchiseRepository franchiseRepository) {
        this.franchiseRepository = franchiseRepository;
    }

    public Franchise create(String name) {
        return franchiseRepository.create(Franchise.create(name));
    }

    public Franchise rename(String franchiseId, String name) {
        String id = Ids.requireValid(franchiseId, "franchiseId");
        String newName = Names.normalize(name);
        Franchise current = franchiseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Franchise not found"));
        return franchiseRepository.update(current.rename(newName));
    }
}
