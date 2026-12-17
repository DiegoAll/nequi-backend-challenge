package com.diegoall.franchises.dynamodb.item;

/**
 * Construcción de las claves de la tabla única. Centralizarlas evita prefijos escritos a mano en cada
 * adaptador.
 */
public final class Keys {

    public static final String META = "META";
    public static final String BRANCH_PREFIX = "BRANCH#";
    public static final String GSI1 = "gsi1";

    private Keys() {
    }

    public static String franchisePk(String franchiseId) {
        return "FRANCHISE#" + franchiseId;
    }

    public static String branchSk(String branchId) {
        return BRANCH_PREFIX + branchId;
    }

    public static String productSk(String branchId, String productId) {
        return "PRODUCT#" + branchId + "#" + productId;
    }

    /**
     * Partición del índice gsi1: una por sucursal. Ordenada por stock, permite pedir el producto con
     * más stock de una sucursal en una sola consulta.
     */
    public static String branchIndexPk(String franchiseId, String branchId) {
        return "BRANCH#" + franchiseId + "#" + branchId;
    }
}
