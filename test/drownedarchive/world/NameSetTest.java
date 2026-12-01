package drownedarchive.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;

import org.junit.jupiter.api.Test;

class NameSetTest {

    private final NameSet trident = new NameSet("guard's trident", "trident", "spear");

    @Test
    void matchesMainName() {
        assertTrue(trident.matches("guard's trident"));
    }

    @Test
    void matchesAnyAlias() {
        assertTrue(trident.matches("trident"));
        assertTrue(trident.matches("spear"));
    }

    @Test
    void matchingIgnoresCaseAndSurroundingSpaces() {
        assertTrue(trident.matches("  TriDENT "));
    }

    @Test
    void doesNotMatchOtherWordsOrNull() {
        assertFalse(trident.matches("sword"));
        assertFalse(trident.matches(null));
    }

    @Test
    void nameIsKeptAsWrittenForDisplay() {
        assertEquals("guard's trident", trident.getName());
    }

    @Test
    void allListsNormalisedNameThenAliases() {
        assertEquals(Arrays.asList("shell key", "key"), new NameSet(" Shell Key", "KEY").all());
    }

    @Test
    void rejectsMissingNameOrAlias() {
        assertThrows(IllegalArgumentException.class, () -> new NameSet(null));
        assertThrows(IllegalArgumentException.class, () -> new NameSet("  "));
        assertThrows(IllegalArgumentException.class, () -> new NameSet("key", ""));
    }

    @Test
    void rejectsAliasThatRepeatsAName() {
        assertThrows(IllegalArgumentException.class, () -> new NameSet("key", "Key"));
    }
}
