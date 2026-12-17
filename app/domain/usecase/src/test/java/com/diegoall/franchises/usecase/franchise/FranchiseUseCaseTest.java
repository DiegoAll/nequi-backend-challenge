package com.diegoall.franchises.usecase.franchise;

import com.diegoall.franchises.model.exception.InvalidDataException;
import com.diegoall.franchises.model.exception.ResourceNotFoundException;
import com.diegoall.franchises.model.franchise.Franchise;
import com.diegoall.franchises.model.franchise.gateways.FranchiseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FranchiseUseCaseTest {

    private FranchiseRepository franchiseRepository;
    private FranchiseUseCase franchiseUseCase;

    @BeforeEach
    void setUp() {
        franchiseRepository = mock(FranchiseRepository.class);
        franchiseUseCase = new FranchiseUseCase(franchiseRepository);
        when(franchiseRepository.create(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(franchiseRepository.update(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void createPersistsANewFranchise() {
        Franchise created = franchiseUseCase.create("Acme Coffee");

        assertEquals("Acme Coffee", created.name());
        verify(franchiseRepository).create(created);
    }

    @Test
    void createRejectsBlankNameWithoutTouchingTheRepository() {
        assertThrows(InvalidDataException.class, () -> franchiseUseCase.create(" "));
        verify(franchiseRepository, never()).create(any());
    }

    @Test
    void renameUpdatesTheExistingFranchise() {
        Franchise existing = Franchise.create("Acme Coffee");
        when(franchiseRepository.findById(existing.id())).thenReturn(Optional.of(existing));

        Franchise renamed = franchiseUseCase.rename(existing.id(), "Acme Tea");

        assertEquals(existing.id(), renamed.id());
        assertEquals("Acme Tea", renamed.name());
        verify(franchiseRepository).update(renamed);
    }

    @Test
    void renameFailsWhenTheFranchiseDoesNotExist() {
        String id = UUID.randomUUID().toString();
        when(franchiseRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> franchiseUseCase.rename(id, "Acme Tea"));
        verify(franchiseRepository, never()).update(any());
    }

    @Test
    void renameValidatesInputBeforeQueryingTheRepository() {
        assertThrows(InvalidDataException.class, () -> franchiseUseCase.rename("not-a-uuid", "Acme Tea"));
        assertThrows(InvalidDataException.class, () -> franchiseUseCase.rename(UUID.randomUUID().toString(), ""));
        verify(franchiseRepository, never()).findById(any());
    }
}
