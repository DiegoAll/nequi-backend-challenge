package com.diegoall.franchises.model.product;

import com.diegoall.franchises.model.exception.InvalidDataException;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProductTest {

    private static final String FRANCHISE_ID = UUID.randomUUID().toString();
    private static final String BRANCH_ID = UUID.randomUUID().toString();

    @Test
    void createKeepsTheHierarchyAndStock() {
        Product product = Product.create(FRANCHISE_ID, BRANCH_ID, " Espresso beans ", 25);

        assertEquals(FRANCHISE_ID, product.franchiseId());
        assertEquals(BRANCH_ID, product.branchId());
        assertEquals("Espresso beans", product.name());
        assertEquals(25, product.stock());
    }

    @Test
    void zeroStockIsAllowed() {
        assertEquals(0, Product.create(FRANCHISE_ID, BRANCH_ID, "Espresso", 0).stock());
    }

    @Test
    void negativeOrMissingStockIsRejected() {
        assertThrows(InvalidDataException.class, () -> Product.create(FRANCHISE_ID, BRANCH_ID, "Espresso", -1));
        assertThrows(InvalidDataException.class, () -> Product.create(FRANCHISE_ID, BRANCH_ID, "Espresso", null));
    }

    @Test
    void renameAndWithStockKeepTheIdentity() {
        Product product = Product.create(FRANCHISE_ID, BRANCH_ID, "Espresso", 10);

        Product renamed = product.rename("Decaf");
        Product restocked = product.withStock(40);

        assertEquals(product.id(), renamed.id());
        assertEquals("Decaf", renamed.name());
        assertEquals(10, renamed.stock());
        assertEquals(product.id(), restocked.id());
        assertEquals(40, restocked.stock());
    }
}
