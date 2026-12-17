package com.diegoall.franchises.dynamodb.item;

/**
 * Construcción de las claves de la tabla única. Centralizarlas evita prefijos escritos a mano en cada
 * adaptador.
 */
public final class Keys {

    public static final String META = "META";

    private Keys() {
    }

    public static String franchisePk(String franchiseId) {
        return "FRANCHISE#" + franchiseId;
    }

    public static String branchSk(String branchId) {
        return "BRANCH#" + branchId;
    }
}
