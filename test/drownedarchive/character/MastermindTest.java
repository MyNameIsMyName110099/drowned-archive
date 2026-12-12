package drownedarchive.character;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import drownedarchive.item.Artifact;
import drownedarchive.world.NameSet;
import drownedarchive.world.Ruin;

class MastermindTest {

    private static final String WARD_TEXT = "Your strike passes through her like smoke.";

    private final Ruin ruin = new Ruin("Test Ruin", 1, 1);
    private final Player player = new Player(ruin.addChamber(0, 0, "Vault", "A vault."));
    private final Mastermind archivist = new Mastermind(new NameSet("first archivist", "archivist"),
            "A pale figure.", 30, 6, "She crumbles to dust.", "broken seal", WARD_TEXT);

    private static Artifact brokenSeal() {
        return new Artifact(new NameSet("broken seal", "seal"), "Half a seal.", "It once held her.");
    }

    @Test
    void isTheRuinGuardianWithLastWords() {
        assertTrue(archivist.isRuinGuardian());
        assertEquals("She crumbles to dust.", archivist.defeatText());
    }

    @Test
    void wardedWithoutBreaker() {
        assertEquals(Optional.of(WARD_TEXT), archivist.wardAgainst(player));
    }

    @Test
    void notWardedWithBreaker() {
        player.take(brokenSeal());
        assertFalse(archivist.wardAgainst(player).isPresent());
    }

    @Test
    void blankBreakerOrWardTextRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Mastermind(new NameSet("archivist"),
                "A figure.", 30, 6, "Dust.", " ", WARD_TEXT));
        assertThrows(IllegalArgumentException.class, () -> new Mastermind(new NameSet("archivist"),
                "A figure.", 30, 6, "Dust.", "broken seal", ""));
    }

    @Test
    void ordinaryCreaturesAreNeverWarded() {
        SeaCreature eel = new SeaCreature(new NameSet("eel"), "An eel.", 6, 2);
        CorruptedWarrior warrior = new CorruptedWarrior(new NameSet("warrior"), "A guard.", 16, 5, "Still.");
        assertFalse(eel.wardAgainst(player).isPresent());
        assertFalse(warrior.wardAgainst(player).isPresent());
    }
}
