package com.diegoall.franchises.usecase.product;

import com.diegoall.franchises.model.branch.Branch;
import com.diegoall.franchises.model.branch.gateways.BranchRepository;
import com.diegoall.franchises.model.exception.InvalidDataException;
import com.diegoall.franchises.model.exception.ResourceNotFoundException;
import com.diegoall.franchises.model.franchise.Franchise;
import com.diegoall.franchises.model.franchise.gateways.FranchiseRepository;
import com.diegoall.franchises.model.product.Product;
import com.diegoall.franchises.model.product.TopStockProduct;
import com.diegoall.franchises.model.product.gateways.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TopStockProductUseCaseTest {

    private final Franchise franchise = Franchise.create("Acme Coffee");

    private FranchiseRepository franchiseRepository;
    private BranchRepository branchRepository;
    private ProductRepository productRepository;
    private TopStockProductUseCase useCase;

    @BeforeEach
    void setUp() {
        franchiseRepository = mock(FranchiseRepository.class);
        branchRepository = mock(BranchRepository.class);
        productRepository = mock(ProductRepository.class);
        useCase = new TopStockProductUseCase(franchiseRepository, branchRepository, productRepository);
        when(franchiseRepository.findById(franchise.id())).thenReturn(Optional.of(franchise));
    }

    @Test
    void returnsOneProductPerBranchAndSkipsBranchesWithoutProducts() {
        Branch downtown = Branch.create(franchise.id(), "Downtown");
        Branch airport = Branch.create(franchise.id(), "Airport");
        Product espresso = Product.create(franchise.id(), downtown.id(), "Espresso", 40);
        when(branchRepository.findByFranchise(franchise.id())).thenReturn(List.of(downtown, airport));
        when(productRepository.findTopByStock(franchise.id(), downtown.id())).thenReturn(Optional.of(espresso));
        when(productRepository.findTopByStock(franchise.id(), airport.id())).thenReturn(Optional.empty());

        List<TopStockProduct> result = useCase.findByFranchise(franchise.id());

        assertEquals(List.of(new TopStockProduct(downtown, espresso)), result);
    }

    @Test
    void aFranchiseWithoutBranchesReturnsAnEmptyList() {
        when(branchRepository.findByFranchise(franchise.id())).thenReturn(List.of());

        assertTrue(useCase.findByFranchise(franchise.id()).isEmpty());
    }

    @Test
    void aMissingFranchiseFailsWithNotFound() {
        String missingId = Franchise.create("Ghost").id();
        when(franchiseRepository.findById(missingId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> useCase.findByFranchise(missingId));
        verify(branchRepository, never()).findByFranchise(anyString());
    }

    @Test
    void anInvalidFranchiseIdIsRejectedWithoutQuerying() {
        assertThrows(InvalidDataException.class, () -> useCase.findByFranchise("not-a-uuid"));
        verify(franchiseRepository, never()).findById(anyString());
    }
}
