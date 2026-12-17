package com.diegoall.franchises.usecase.branch;

import com.diegoall.franchises.model.branch.Branch;
import com.diegoall.franchises.model.branch.gateways.BranchRepository;
import com.diegoall.franchises.model.common.Ids;
import com.diegoall.franchises.model.common.Names;
import com.diegoall.franchises.model.exception.ResourceNotFoundException;

public class BranchUseCase {

    private final BranchRepository branchRepository;

    public BranchUseCase(BranchRepository branchRepository) {
        this.branchRepository = branchRepository;
    }

    public Branch create(String franchiseId, String name) {
        return branchRepository.create(Branch.create(franchiseId, name));
    }

    public Branch rename(String franchiseId, String branchId, String name) {
        String validFranchiseId = Ids.requireValid(franchiseId, "franchiseId");
        String validBranchId = Ids.requireValid(branchId, "branchId");
        String newName = Names.normalize(name);
        Branch current = branchRepository.findById(validFranchiseId, validBranchId)
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found"));
        return branchRepository.update(current.rename(newName));
    }
}
