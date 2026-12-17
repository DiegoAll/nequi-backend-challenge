package com.diegoall.franchises.model.branch;

import com.diegoall.franchises.model.exception.InvalidDataException;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BranchTest {

    private static final String FRANCHISE_ID = UUID.randomUUID().toString();

    @Test
    void createBelongsToTheFranchiseAndTrimsName() {
        Branch branch = Branch.create(FRANCHISE_ID, "  Downtown ");

        assertEquals(FRANCHISE_ID, branch.franchiseId());
        assertEquals("Downtown", branch.name());
        assertNotEquals(FRANCHISE_ID, branch.id());
    }

    @Test
    void renameKeepsIdAndFranchise() {
        Branch branch = Branch.create(FRANCHISE_ID, "Downtown");

        Branch renamed = branch.rename("Uptown");

        assertEquals(branch.id(), renamed.id());
        assertEquals(FRANCHISE_ID, renamed.franchiseId());
        assertEquals("Uptown", renamed.name());
    }

    @Test
    void invalidFranchiseIdOrNameIsRejected() {
        assertThrows(InvalidDataException.class, () -> Branch.create("not-a-uuid", "Downtown"));
        assertThrows(InvalidDataException.class, () -> Branch.create(FRANCHISE_ID, " "));
    }
}
