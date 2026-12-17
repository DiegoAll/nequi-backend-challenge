package com.diegoall.franchises.usecase.branch;

import com.diegoall.franchises.model.branch.Branch;
import com.diegoall.franchises.model.branch.gateways.BranchRepository;
import com.diegoall.franchises.model.exception.InvalidDataException;
import com.diegoall.franchises.model.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BranchUseCaseTest {

    private static final String FRANCHISE_ID = UUID.randomUUID().toString();

    private BranchRepository branchRepository;
    private BranchUseCase branchUseCase;

    @BeforeEach
    void setUp() {
        branchRepository = mock(BranchRepository.class);
        branchUseCase = new BranchUseCase(branchRepository);
        when(branchRepository.create(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(branchRepository.update(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void createPersistsTheBranchUnderItsFranchise() {
        Branch created = branchUseCase.create(FRANCHISE_ID, "Downtown");

        assertEquals(FRANCHISE_ID, created.franchiseId());
        verify(branchRepository).create(created);
    }

    @Test
    void renameUpdatesTheExistingBranch() {
        Branch existing = Branch.create(FRANCHISE_ID, "Downtown");
        when(branchRepository.findById(FRANCHISE_ID, existing.id())).thenReturn(Optional.of(existing));

        Branch renamed = branchUseCase.rename(FRANCHISE_ID, existing.id(), "Uptown");

        assertEquals("Uptown", renamed.name());
        verify(branchRepository).update(renamed);
    }

    @Test
    void renameFailsWhenTheBranchDoesNotExist() {
        String branchId = UUID.randomUUID().toString();
        when(branchRepository.findById(FRANCHISE_ID, branchId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> branchUseCase.rename(FRANCHISE_ID, branchId, "Uptown"));
        verify(branchRepository, never()).update(any());
    }

    @Test
    void renameValidatesInputBeforeQueryingTheRepository() {
        assertThrows(InvalidDataException.class, () -> branchUseCase.rename(FRANCHISE_ID, "bad", "Uptown"));
        verify(branchRepository, never()).findById(anyString(), anyString());
    }
}
