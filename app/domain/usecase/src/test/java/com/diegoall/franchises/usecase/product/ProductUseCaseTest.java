package com.diegoall.franchises.usecase.product;

import com.diegoall.franchises.model.exception.InvalidDataException;
import com.diegoall.franchises.model.exception.ResourceNotFoundException;
import com.diegoall.franchises.model.product.Product;
import com.diegoall.franchises.model.product.gateways.ProductRepository;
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

class ProductUseCaseTest {

    private static final String FRANCHISE_ID = UUID.randomUUID().toString();
    private static final String BRANCH_ID = UUID.randomUUID().toString();

    private ProductRepository productRepository;
    private ProductUseCase productUseCase;

    @BeforeEach
    void setUp() {
        productRepository = mock(ProductRepository.class);
        productUseCase = new ProductUseCase(productRepository);
        when(productRepository.create(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(productRepository.update(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void createPersistsTheProductInItsBranch() {
        Product created = productUseCase.create(FRANCHISE_ID, BRANCH_ID, "Espresso", 25);

        assertEquals(BRANCH_ID, created.branchId());
        verify(productRepository).create(created);
    }

    @Test
    void createRejectsNegativeStockWithoutTouchingTheRepository() {
        assertThrows(InvalidDataException.class, () -> productUseCase.create(FRANCHISE_ID, BRANCH_ID, "Espresso", -5));
        verify(productRepository, never()).create(any());
    }

    @Test
    void renameKeepsTheStock() {
        Product existing = Product.create(FRANCHISE_ID, BRANCH_ID, "Espresso", 25);
        when(productRepository.findById(FRANCHISE_ID, BRANCH_ID, existing.id())).thenReturn(Optional.of(existing));

        Product renamed = productUseCase.rename(FRANCHISE_ID, BRANCH_ID, existing.id(), "Decaf");

        assertEquals("Decaf", renamed.name());
        assertEquals(25, renamed.stock());
    }

    @Test
    void renameFailsWhenTheProductDoesNotExist() {
        String productId = UUID.randomUUID().toString();
        when(productRepository.findById(FRANCHISE_ID, BRANCH_ID, productId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> productUseCase.rename(FRANCHISE_ID, BRANCH_ID, productId, "Decaf"));
    }

    @Test
    void updateStockReplacesTheCurrentValueAndKeepsTheName() {
        Product existing = Product.create(FRANCHISE_ID, BRANCH_ID, "Espresso", 25);
        when(productRepository.findById(FRANCHISE_ID, BRANCH_ID, existing.id())).thenReturn(Optional.of(existing));

        Product updated = productUseCase.updateStock(FRANCHISE_ID, BRANCH_ID, existing.id(), 40);

        assertEquals(40, updated.stock());
        assertEquals("Espresso", updated.name());
        verify(productRepository).update(updated);
    }

    @Test
    void updateStockRejectsNegativeValuesBeforeQueryingTheRepository() {
        String productId = UUID.randomUUID().toString();

        assertThrows(InvalidDataException.class,
                () -> productUseCase.updateStock(FRANCHISE_ID, BRANCH_ID, productId, -1));
        verify(productRepository, never()).findById(anyString(), anyString(), anyString());
    }

    @Test
    void updateStockFailsWhenTheProductDoesNotExist() {
        String productId = UUID.randomUUID().toString();
        when(productRepository.findById(FRANCHISE_ID, BRANCH_ID, productId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> productUseCase.updateStock(FRANCHISE_ID, BRANCH_ID, productId, 40));
        verify(productRepository, never()).update(any());
    }

    @Test
    void deleteValidatesIdsAndDelegates() {
        String productId = UUID.randomUUID().toString();

        productUseCase.delete(FRANCHISE_ID, BRANCH_ID, productId);

        verify(productRepository).delete(FRANCHISE_ID, BRANCH_ID, productId);
    }

    @Test
    void deleteRejectsAnInvalidIdWithoutTouchingTheRepository() {
        assertThrows(InvalidDataException.class, () -> productUseCase.delete(FRANCHISE_ID, BRANCH_ID, "bad"));
        verify(productRepository, never()).delete(anyString(), anyString(), anyString());
    }
}
