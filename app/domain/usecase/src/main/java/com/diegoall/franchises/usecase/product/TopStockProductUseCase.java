package com.diegoall.franchises.usecase.product;

import com.diegoall.franchises.model.branch.gateways.BranchRepository;
import com.diegoall.franchises.model.common.Ids;
import com.diegoall.franchises.model.exception.ResourceNotFoundException;
import com.diegoall.franchises.model.franchise.gateways.FranchiseRepository;
import com.diegoall.franchises.model.product.TopStockProduct;
import com.diegoall.franchises.model.product.gateways.ProductRepository;

import java.util.List;

/**
 * Producto con más stock de cada sucursal de una franquicia. Las sucursales sin productos no aparecen
 * en el resultado.
 */
public class TopStockProductUseCase {

    private final FranchiseRepository franchiseRepository;
    private final BranchRepository branchRepository;
    private final ProductRepository productRepository;

    public TopStockProductUseCase(FranchiseRepository franchiseRepository,
                                  BranchRepository branchRepository,
                                  ProductRepository productRepository) {
        this.franchiseRepository = franchiseRepository;
        this.branchRepository = branchRepository;
        this.productRepository = productRepository;
    }

    /**
     * Una franquicia sin sucursales devuelve una lista vacía; una franquicia inexistente, 404. Sin esta
     * verificación ambos casos responderían igual.
     */
    public List<TopStockProduct> findByFranchise(String franchiseId) {
        String validFranchiseId = Ids.requireValid(franchiseId, "franchiseId");
        franchiseRepository.findById(validFranchiseId)
                .orElseThrow(() -> new ResourceNotFoundException("Franchise not found"));
        return branchRepository.findByFranchise(validFranchiseId).stream()
                .flatMap(branch -> productRepository.findTopByStock(validFranchiseId, branch.id())
                        .map(product -> new TopStockProduct(branch, product))
                        .stream())
                .toList();
    }
}
