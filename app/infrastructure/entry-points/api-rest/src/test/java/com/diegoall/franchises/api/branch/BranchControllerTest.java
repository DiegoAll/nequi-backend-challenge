package com.diegoall.franchises.api.branch;

import com.diegoall.franchises.api.ControllerTestSupport;
import com.diegoall.franchises.model.branch.Branch;
import com.diegoall.franchises.model.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

class BranchControllerTest extends ControllerTestSupport {

    private static final String FRANCHISE_ID = UUID.randomUUID().toString();

    @Test
    void createReturns201WithLocationAndBody() {
        Branch branch = Branch.create(FRANCHISE_ID, "Downtown");
        when(branchUseCase.create(FRANCHISE_ID, "Downtown")).thenReturn(branch);

        client.post()
                .uri("/api/v1/franchises/{franchiseId}/branches", FRANCHISE_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"name\":\"Downtown\"}")
                .exchange()
                .expectStatus().isCreated()
                .expectHeader().location("/api/v1/franchises/" + FRANCHISE_ID + "/branches/" + branch.id())
                .expectBody()
                .jsonPath("$.franchiseId").isEqualTo(FRANCHISE_ID)
                .jsonPath("$.name").isEqualTo("Downtown");
    }

    @Test
    void createUnderAMissingFranchiseReturns404() {
        when(branchUseCase.create(eq(FRANCHISE_ID), anyString()))
                .thenThrow(new ResourceNotFoundException("Franchise not found"));

        client.post()
                .uri("/api/v1/franchises/{franchiseId}/branches", FRANCHISE_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"name\":\"Downtown\"}")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.detail").isEqualTo("Franchise not found");
    }

    @Test
    void renameReturns200WithTheUpdatedBranch() {
        Branch branch = Branch.create(FRANCHISE_ID, "Uptown");
        when(branchUseCase.rename(FRANCHISE_ID, branch.id(), "Uptown")).thenReturn(branch);

        client.patch()
                .uri("/api/v1/franchises/{franchiseId}/branches/{branchId}", FRANCHISE_ID, branch.id())
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"name\":\"Uptown\"}")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.name").isEqualTo("Uptown");
    }
}
