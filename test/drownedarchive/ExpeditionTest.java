package drownedarchive;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

import drownedarchive.character.CorruptedWarrior;
import drownedarchive.item.Artifact;
import drownedarchive.item.HealingKelp;
import drownedarchive.world.Direction;
import drownedarchive.world.NameSet;
import drownedarchive.world.Ruin;

class ExpeditionTest {

    private static Ruin ruin(String name) {
        Ruin ruin = new Ruin(name, 1, 2);
        ruin.setStart(ruin.addChamber(0, 0, name + " Gate", "The way in."));
        ruin.addChamber(0, 1, name + " Hall", "A hall.");
        return ruin;
    }

    private static Artifact artifact(String name) {
        return new Artifact(new NameSet(name), "An old " + name + ".", "A clue from the " + name + ".");
    }

    private final Ruin first = ruin("First");
    private final Ruin second = ruin("Second");
    private final Expedition expedition = new Expedition(Arrays.asList(first, second));

    @Test
    void startsAtFirstRuinsStart() {
        assertSame(first, expedition.currentRuin());
        assertSame(first.getStart(), expedition.getPlayer().getLocation());
    }

    @Test
    void advanceMovesToNextRuinsStart() {
        expedition.advance();
        assertSame(second, expedition.currentRuin());
        assertSame(second.getStart(), expedition.getPlayer().getLocation());
    }

    @Test
    void advanceHealsToFull() {
        expedition.getPlayer().takeDamage(7);
        expedition.advance();
        assertEquals(expedition.getPlayer().getMaxHealth(), expedition.getPlayer().getHealth());
    }

    @Test
    void advanceKeepsInventoryAndJournal() {
        expedition.getPlayer().take(artifact("tablet"));
        expedition.advance();
        assertTrue(expedition.getPlayer().getInventory().find("tablet").isPresent());
        assertEquals(1, expedition.getPlayer().getJournal().entries().size());
    }

    @Test
    void isFinalRuinOnlyOnLast() {
        assertFalse(expedition.isFinalRuin());
        expedition.advance();
        assertTrue(expedition.isFinalRuin());
    }

    @Test
    void advancePastFinalRuinThrows() {
        expedition.advance();
        assertThrows(IllegalStateException.class, expedition::advance);
    }

    @Test
    void emptyRuinListRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Expedition(Collections.<Ruin>emptyList()));
    }

    @Test
    void nullRuinListRejected() {
        assertThrows(NullPointerException.class, () -> new Expedition(null));
        assertThrows(NullPointerException.class, () -> new Expedition(Arrays.asList(first, null)));
    }

    @Test
    void laterChangesToTheGivenListDontAffectIt() {
        List<Ruin> ruins = new ArrayList<>(Collections.singletonList(first));
        Expedition single = new Expedition(ruins);
        ruins.add(second);
        assertTrue(single.isFinalRuin());
    }

    @Test
    void totalCluesCountsArtifactsInEveryRuin() {
        first.getStart().addItem(artifact("tablet"));
        first.getStart().addItem(new HealingKelp(new NameSet("kelp"), "Kelp.", 3));
        second.getStart().addItem(artifact("mural shard"));
        assertEquals(2, new Expedition(Arrays.asList(first, second)).totalClues());
    }

    @Test
    void totalCluesUnchangedAfterArtifactsAreTaken() {
        first.getStart().addItem(artifact("tablet"));
        Expedition withClue = new Expedition(Arrays.asList(first, second));
        withClue.getPlayer().take(first.getStart().takeItem("tablet").get());
        assertEquals(1, withClue.totalClues());
    }

    // Beating a boss shows the ruin's chapter end, so a boss with no ending to show is a content bug.
    @Test
    void ruinWithAGuardianNeedsAChapterEnd() {
        first.getStart().neighbour(Direction.EAST).get().setCreature(new CorruptedWarrior(
                new NameSet("warrior"), "A warrior.", 8, 5, "Her last words."));
        assertThrows(IllegalArgumentException.class, () -> new Expedition(Arrays.asList(first, second)));
        first.setChapterEnd("The first ruin is behind you.");
        new Expedition(Arrays.asList(first, second));
    }
}
