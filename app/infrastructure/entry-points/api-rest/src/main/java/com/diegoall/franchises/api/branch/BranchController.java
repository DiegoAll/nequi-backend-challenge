package com.diegoall.franchises.api.branch;

import com.diegoall.franchises.api.dto.BranchResponse;
import com.diegoall.franchises.api.dto.NameRequest;
import com.diegoall.franchises.model.branch.Branch;
import com.diegoall.franchises.usecase.branch.BranchUseCase;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping(value = "/api/v1/franchises/{franchiseId}/branches", produces = MediaType.APPLICATION_JSON_VALUE)
public class BranchController {

    private final BranchUseCase branchUseCase;

    public BranchController(BranchUseCase branchUseCase) {
        this.branchUseCase = branchUseCase;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<BranchResponse> create(@PathVariable("franchiseId") String franchiseId,
                                                 @Valid @RequestBody NameRequest request) {
        Branch branch = branchUseCase.create(franchiseId, request.name());
        return ResponseEntity
                .created(URI.create("/api/v1/franchises/" + franchiseId + "/branches/" + branch.id()))
                .body(BranchResponse.from(branch));
    }

    @PatchMapping(path = "/{branchId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public BranchResponse rename(@PathVariable("franchiseId") String franchiseId,
                                 @PathVariable("branchId") String branchId,
                                 @Valid @RequestBody NameRequest request) {
        return BranchResponse.from(branchUseCase.rename(franchiseId, branchId, request.name()));
    }
}
