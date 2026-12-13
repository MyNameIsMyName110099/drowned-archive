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
import drownedarchive.character.Mastermind;
import drownedarchive.item.Artifact;
import drownedarchive.item.HealingKelp;
import drownedarchive.world.Direction;
import drownedarchive.world.NameSet;
import drownedarchive.world.Ruin;

class ExpeditionTest {

    // [Gate: start] [Hall]
    private static Ruin ruin(String name) {
        Ruin ruin = new Ruin(name, 1, 2);
        ruin.setStart(ruin.addChamber(0, 0, name + " Gate", "The way in."));
        ruin.addChamber(0, 1, name + " Hall", "A hall.");
        return ruin;
    }

    // Puts a boss in the Hall and gives the ruin the chapter end every boss needs.
    private static Ruin withBoss(Ruin ruin) {
        ruin.getStart().neighbour(Direction.EAST).get().setCreature(new CorruptedWarrior(
                new NameSet("warrior"), "A warrior.", 8, 5, "Her last words."));
        ruin.setChapterEnd(ruin.getName() + " is behind you.");
        return ruin;
    }

    private static Artifact artifact(String name) {
        return new Artifact(new NameSet(name), "An old " + name + ".", "A clue from the " + name + ".");
    }

    private final Ruin first = withBoss(ruin("First"));
    private final Ruin second = withBoss(ruin("Second"));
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
        List<Ruin> ruins = new ArrayList<>(Collections.singletonList(second));
        Expedition single = new Expedition(ruins);
        ruins.add(ruin("Third"));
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

    // Content mistakes must show when the world is built, not after an hour of play.
    @Test
    void laterRuinWithoutStartRejected() {
        Ruin noStart = new Ruin("No Start", 1, 1);
        noStart.addChamber(0, 0, "Room", "A room.");
        assertThrows(IllegalStateException.class, () -> new Expedition(Arrays.asList(first, noStart)));
    }

    @Test
    void sameRuinTwiceRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Expedition(Arrays.asList(first, first)));
    }

    // Only a boss's fall moves the player on, so a ruin before the last one needs a boss.
    @Test
    void ruinBeforeTheLastNeedsABoss() {
        assertThrows(IllegalArgumentException.class, () -> new Expedition(Arrays.asList(ruin("Bossless"), second)));
    }

    // Only the last boss's fall wins, so a run of several ruins must end with one.
    @Test
    void lastOfSeveralRuinsNeedsABoss() {
        assertThrows(IllegalArgumentException.class, () -> new Expedition(Arrays.asList(first, ruin("Bossless End"))));
    }

    @Test
    void ruinWithTwoBossesRejected() {
        Ruin crowded = withBoss(ruin("Crowded"));
        crowded.getStart().setCreature(new CorruptedWarrior(new NameSet("captain"), "A captain.", 8, 5, "Gone."));
        assertThrows(IllegalArgumentException.class, () -> new Expedition(Collections.singletonList(crowded)));
    }

    @Test
    void ruinWithABossNeedsAChapterEnd() {
        Ruin noEnding = ruin("No Ending");
        noEnding.getStart().setCreature(new CorruptedWarrior(new NameSet("warrior"), "A warrior.", 8, 5, "Gone."));
        assertThrows(IllegalArgumentException.class, () -> new Expedition(Collections.singletonList(noEnding)));
    }

    @Test
    void mastermindsWardBreakerMustExistSomewhere() {
        Ruin vault = ruin("Vault");
        vault.setChapterEnd("The end.");
        vault.getStart().setCreature(new Mastermind(new NameSet("archivist"), "A figure.", 10, 5, "Dust.",
                "broken seel", "Your blow passes through her."));
        first.getStart().addItem(artifact("broken seal"));
        assertThrows(IllegalArgumentException.class, () -> new Expedition(Arrays.asList(first, vault)));
    }

    @Test
    void mastermindsWardBreakerInAnEarlierRuinIsFine() {
        Ruin vault = ruin("Vault");
        vault.setChapterEnd("The end.");
        vault.getStart().setCreature(new Mastermind(new NameSet("archivist"), "A figure.", 10, 5, "Dust.",
                "seal", "Your blow passes through her."));
        first.getStart().addItem(new Artifact(new NameSet("broken seal", "seal"), "Half a seal.", "It held her."));
        assertEquals(1, new Expedition(Arrays.asList(first, vault)).totalClues());
    }
}
