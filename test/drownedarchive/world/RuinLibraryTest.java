package drownedarchive.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import drownedarchive.GameEngine;
import drownedarchive.Outcome;
import drownedarchive.character.Creature;
import drownedarchive.item.Item;

/*
 * These check the actual game content, so a typo in a row/column number
 * (like a chamber that can't be reached) gets caught here instead of mid-game.
 */
class RuinLibraryTest {

    private final Ruin coralGate = RuinLibrary.coralGate();

    @Test
    void coralGateStartsAtTheGate() {
        assertEquals("The Coral Gate", coralGate.getStart().getTitle());
    }

    @Test
    void everyChamberReachableFromStart() {
        Set<Ruin.Chamber> visited = new HashSet<>();
        Deque<Ruin.Chamber> toVisit = new ArrayDeque<>();
        toVisit.add(coralGate.getStart());
        while (!toVisit.isEmpty()) {
            Ruin.Chamber current = toVisit.poll();
            if (visited.add(current)) {
                for (Direction direction : current.exits()) {
                    current.neighbour(direction).ifPresent(toVisit::add);
                }
            }
        }
        assertEquals(new HashSet<>(coralGate.allChambers()), visited);
    }

    @Test
    void everyChamberHasTitleDescriptionAndAnExit() {
        for (Ruin.Chamber chamber : coralGate.allChambers()) {
            assertFalse(chamber.getTitle().trim().isEmpty(), chamber + " has no title");
            assertFalse(chamber.getDescription().trim().isEmpty(), chamber + " has no description");
            assertFalse(chamber.exits().isEmpty(), chamber + " has no exits");
        }
    }

    @Test
    void everyChamberHasSomethingToExamine() {
        for (Ruin.Chamber chamber : coralGate.allChambers()) {
            assertFalse(chamber.featureNames().isEmpty(), chamber + " has nothing to examine");
        }
    }

    // The intended route: arm up, grab the key and kelp, clear the eel, collect both
    // artifacts, then open the vault and fight the warrior.
    private static final String[] ROUTE_TO_BOSS = {
        "north", "take trident",
        "east", "take shell key", "take healing kelp",
        "west", "north", "attack eel", "attack eel", "take sigil",
        "west", "take tablet",
        "east", "east", "use key", "east",
    };

    private static GameEngine playToBoss() {
        GameEngine game = new GameEngine(RuinLibrary.coralGate());
        for (String command : ROUTE_TO_BOSS) {
            game.handle(command);
        }
        return game;
    }

    @Test
    void winningRouteReachesChapterEnd() {
        GameEngine game = playToBoss();
        for (int i = 0; i < 3; i++) {
            game.handle("attack warrior");
        }
        // Balance check: the trident wins with 3 health to spare even without the kelp.
        assertTrue(game.handle("i").contains("Health: 3/20"));
        assertTrue(game.handle("attack warrior").contains("CHAPTER ONE COMPLETE"));
        assertEquals(Outcome.WON, game.getOutcome());
    }

    @Test
    void fightingTheBossUnarmedLoses() {
        GameEngine game = new GameEngine(RuinLibrary.coralGate());
        for (String command : new String[] {"north", "east", "take key", "north", "use key", "east"}) {
            game.handle(command);
        }
        for (int i = 0; i < 20 && game.isRunning(); i++) {
            game.handle("attack warrior");
        }
        assertEquals(Outcome.LOST, game.getOutcome());
    }

    @Test
    void bothArtifactsEndUpInTheJournal() {
        String journal = playToBoss().handle("journal");
        assertTrue(journal.contains("unbroken tablet"), journal);
        assertTrue(journal.contains("warrior's sigil"), journal);
    }

    @Test
    void healingKelpCanBeCalledJustKelp() {
        GameEngine game = new GameEngine(RuinLibrary.coralGate());
        game.handle("north");
        game.handle("east");
        game.handle("take kelp");
        assertTrue(game.handle("use kelp").contains("not hurt"));
    }

    @Test
    void vaultIsSealedUntilTheShellKeyIsUsed() {
        GameEngine game = new GameEngine(RuinLibrary.coralGate());
        game.handle("north");
        game.handle("east");
        game.handle("north");
        assertTrue(game.handle("east").contains("sealed"));
    }

    @Test
    void theOnlyRuinGuardianIsTheCorruptedWarrior() {
        List<String> guardians = new ArrayList<>();
        for (Ruin.Chamber chamber : coralGate.allChambers()) {
            chamber.creature().filter(Creature::isRuinGuardian).ifPresent(c -> guardians.add(c.getName()));
        }
        assertEquals(Arrays.asList("corrupted warrior"), guardians);
    }

    @Test
    void itemNamesAreUniqueAcrossTheWholeRuin() {
        // The inventory holds items from every chamber, so a repeated name would be ambiguous there.
        Set<String> seen = new HashSet<>();
        for (Ruin.Chamber chamber : coralGate.allChambers()) {
            for (Item item : chamber.items()) {
                for (String name : item.getNames().all()) {
                    assertTrue(seen.add(name), "two items are called '" + name + "'");
                }
            }
        }
    }
}
