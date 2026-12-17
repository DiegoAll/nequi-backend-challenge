package com.diegoall.franchises.model.franchise;

import com.diegoall.franchises.model.exception.InvalidDataException;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FranchiseTest {

    @Test
    void createGeneratesUuidAndTrimsName() {
        Franchise franchise = Franchise.create("  Acme Coffee  ");

        assertDoesNotThrow(() -> UUID.fromString(franchise.id()));
        assertEquals("Acme Coffee", franchise.name());
    }

    @Test
    void renameKeepsTheSameId() {
        Franchise franchise = Franchise.create("Acme Coffee");

        Franchise renamed = franchise.rename("Acme Tea");

        assertEquals(franchise.id(), renamed.id());
        assertEquals("Acme Tea", renamed.name());
    }

    @Test
    void blankNameIsRejected() {
        assertThrows(InvalidDataException.class, () -> Franchise.create("   "));
        assertThrows(InvalidDataException.class, () -> Franchise.create(null));
    }

    @Test
    void nameLongerThan100CharactersIsRejected() {
        String longName = "a".repeat(101);

        assertThrows(InvalidDataException.class, () -> Franchise.create(longName));
    }

    @Test
    void invalidIdIsRejected() {
        assertThrows(InvalidDataException.class, () -> new Franchise("not-a-uuid", "Acme"));
    }
}
