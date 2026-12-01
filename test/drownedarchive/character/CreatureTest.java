package drownedarchive.character;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import drownedarchive.world.NameSet;

class CreatureTest {

    private final SeaCreature eel = new SeaCreature(new NameSet("corrupted eel", "eel"), "A black eel.", 6, 2);
    private final CorruptedWarrior warrior = new CorruptedWarrior(
            new NameSet("corrupted warrior", "warrior"), "A twisted guard.", 16, 5, "She falls still.");

    @Test
    void hitsForItsFixedDamage() {
        assertEquals(2, eel.attackDamage());
        assertEquals(5, warrior.attackDamage());
    }

    @Test
    void startsAtFullHealth() {
        assertEquals(6, eel.getHealth());
    }

    @Test
    void seaCreatureIsNotTheRuinGuardian() {
        assertFalse(eel.isRuinGuardian());
    }

    @Test
    void corruptedWarriorGuardsTheRuinAndHasLastWords() {
        assertTrue(warrior.isRuinGuardian());
        assertEquals("She falls still.", warrior.defeatText());
    }

    @Test
    void seaCreatureHasAGenericDefeatLine() {
        assertTrue(eel.defeatText().contains("corrupted eel"));
    }

    @Test
    void matchesItsNameAndAliases() {
        assertTrue(eel.matches("EEL"));
        assertTrue(eel.matches("corrupted eel"));
        assertFalse(eel.matches("warrior"));
    }

    @Test
    void usesItsNameForDisplay() {
        assertEquals("corrupted eel", eel.getName());
        assertEquals("A black eel.", eel.getDescription());
    }

    @Test
    void rejectsZeroOrNegativeHealthOrDamage() {
        assertThrows(IllegalArgumentException.class, () -> new SeaCreature(new NameSet("eel"), "e", 0, 2));
        assertThrows(IllegalArgumentException.class, () -> new SeaCreature(new NameSet("eel"), "e", 6, 0));
        assertThrows(IllegalArgumentException.class, () -> new SeaCreature(new NameSet("eel"), "e", 6, -1));
    }

    @Test
    void rejectsMissingDescriptionOrLastWords() {
        assertThrows(IllegalArgumentException.class, () -> new SeaCreature(new NameSet("eel"), " ", 6, 2));
        assertThrows(IllegalArgumentException.class,
                () -> new CorruptedWarrior(new NameSet("warrior"), "w", 16, 5, ""));
    }
}
