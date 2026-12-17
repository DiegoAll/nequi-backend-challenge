package com.diegoall.franchises.api.franchise;

import com.diegoall.franchises.api.dto.FranchiseResponse;
import com.diegoall.franchises.api.dto.NameRequest;
import com.diegoall.franchises.model.franchise.Franchise;
import com.diegoall.franchises.usecase.franchise.FranchiseUseCase;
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
@RequestMapping(value = "/api/v1/franchises", produces = MediaType.APPLICATION_JSON_VALUE)
public class FranchiseController {

    private final FranchiseUseCase franchiseUseCase;

    public FranchiseController(FranchiseUseCase franchiseUseCase) {
        this.franchiseUseCase = franchiseUseCase;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<FranchiseResponse> create(@Valid @RequestBody NameRequest request) {
        Franchise franchise = franchiseUseCase.create(request.name());
        return ResponseEntity
                .created(URI.create("/api/v1/franchises/" + franchise.id()))
                .body(FranchiseResponse.from(franchise));
    }

    @PatchMapping(path = "/{franchiseId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public FranchiseResponse rename(@PathVariable("franchiseId") String franchiseId, @Valid @RequestBody NameRequest request) {
        return FranchiseResponse.from(franchiseUseCase.rename(franchiseId, request.name()));
    }
}
