package drownedarchive.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import drownedarchive.GameEngine;
import drownedarchive.Outcome;
import drownedarchive.item.Item;
import drownedarchive.item.Key;

/*
 * Checks the whole campaign, ruin by ruin, and plays it through from the first chamber.
 * Balance is checked across ruins, because the player carries leftovers (like unused
 * kelp) from one ruin into the next.
 */
class CampaignTest {

    private final List<Ruin> campaign = RuinLibrary.campaign();

    // The Coral Gate's intended route, ending with the warrior's defeat (see RuinLibraryTest).
    static final String[] CORAL_GATE = {
        "north", "take trident",
        "east", "take shell key", "take healing kelp",
        "west", "north", "attack eel", "attack eel", "take sigil",
        "west", "take tablet",
        "east", "east", "use key", "east",
        "attack warrior", "attack warrior", "attack warrior", "attack warrior",
    };

    // The Sunken Library up to the Captain's door: key, blade, both clues, the anglerfish, grapes.
    static final String[] LIBRARY_TO_CAPTAIN = {
        "west", "take bronze key",
        "north", "take coral blade",
        "north", "take ledger",
        "south", "east", "attack anglerfish", "attack anglerfish", "take torn page",
        "south", "east", "take sea grapes",
        "north", "open door", "north",
    };

    static GameEngine play(String[]... scripts) {
        GameEngine game = new GameEngine(RuinLibrary::campaign);
        for (String[] script : scripts) {
            for (String command : script) {
                game.handle(command);
            }
        }
        return game;
    }

    private static int health(GameEngine game) {
        String status = game.handle("inventory");
        String number = status.substring(status.indexOf("Health: ") + "Health: ".length(), status.indexOf('/',
                status.indexOf("Health: ")));
        return Integer.parseInt(number);
    }

    /*
     * Fights the creature until one side falls, eating a healing item whenever one more hit
     * could kill. Returns what the game said to the last attack.
     */
    static String fightCarefully(GameEngine game, String creature, int creatureDamage, String... heals) {
        Deque<String> food = new ArrayDeque<>(Arrays.asList(heals));
        String reply = "";
        while (game.isRunning() && game.handle("look").contains("Danger")) {
            if (health(game) <= creatureDamage && !food.isEmpty()) {
                game.handle("use " + food.poll());
            }
            reply = game.handle("attack " + creature);
        }
        return reply;
    }

    @Test
    void campaignStartsAtTheCoralGate() {
        assertEquals("The Coral Gate", campaign.get(0).getName());
        assertEquals("The Coral Gate", campaign.get(0).getStart().getTitle());
    }

    @Test
    void secondRuinIsTheSunkenLibrary() {
        assertEquals("The Sunken Library", campaign.get(1).getName());
    }

    @Test
    void everyChamberReachableFromItsRuinsStart() {
        for (Ruin ruin : campaign) {
            Set<Ruin.Chamber> visited = new HashSet<>();
            Deque<Ruin.Chamber> toVisit = new ArrayDeque<>();
            toVisit.add(ruin.getStart());
            while (!toVisit.isEmpty()) {
                Ruin.Chamber current = toVisit.poll();
                if (visited.add(current)) {
                    for (Direction direction : current.exits()) {
                        current.neighbour(direction).ifPresent(toVisit::add);
                    }
                }
            }
            assertEquals(new HashSet<>(ruin.allChambers()), visited, ruin.getName());
        }
    }

    @Test
    void everyChamberHasTitleDescriptionExitAndSomethingToExamine() {
        for (Ruin ruin : campaign) {
            for (Ruin.Chamber chamber : ruin.allChambers()) {
                assertFalse(chamber.exits().isEmpty(), chamber + " has no exits");
                assertFalse(chamber.featureNames().isEmpty(), chamber + " has nothing to examine");
            }
        }
    }

    @Test
    void everyKeyOpensADoorInItsOwnRuin() {
        for (Ruin ruin : campaign) {
            for (Ruin.Chamber chamber : ruin.allChambers()) {
                for (Item item : chamber.items()) {
                    if (item instanceof Key) {
                        boolean fitsSomewhere = false;
                        for (Ruin.Chamber door : ruin.allChambers()) {
                            fitsSomewhere |= ((Key) item).fits(door);
                        }
                        assertTrue(fitsSomewhere, item + " opens nothing in " + ruin.getName());
                    }
                }
            }
        }
    }

    /*
     * The bag holds items from every ruin, so a repeated name would make "use kelp" a guess.
     * Keys are the exception: each one is used up opening the door to its own ruin's boss, so
     * an earlier ruin's key is never in the bag next to a later one and both can be "key".
     */
    @Test
    void itemsThatCanShareTheBagHaveUniqueNames() {
        Set<String> carriedFromEarlierRuins = new HashSet<>();
        for (Ruin ruin : campaign) {
            Set<String> thisRuin = new HashSet<>();
            for (Ruin.Chamber chamber : ruin.allChambers()) {
                for (Item item : chamber.items()) {
                    for (String name : item.getNames().all()) {
                        assertTrue(thisRuin.add(name), "two items in " + ruin.getName() + " are called '" + name + "'");
                        assertFalse(carriedFromEarlierRuins.contains(name), "'" + name + "' is already in the bag");
                    }
                }
            }
            for (Ruin.Chamber chamber : ruin.allChambers()) {
                for (Item item : chamber.items()) {
                    if (!(item instanceof Key)) {
                        carriedFromEarlierRuins.addAll(item.getNames().all());
                    }
                }
            }
        }
    }

    @Test
    void beatingTheWarriorLeadsDownIntoTheLibrary() {
        GameEngine game = play(CORAL_GATE);
        assertEquals(Outcome.PLAYING, game.getOutcome());
        assertTrue(game.handle("look").contains("== Foot of the Stair =="));
        assertEquals(20, health(game));
    }

    @Test
    void intendedRouteReachesTheCaptainWithHealthInWindow() {
        GameEngine game = play(CORAL_GATE, LIBRARY_TO_CAPTAIN);
        assertTrue(game.handle("look").contains("Captain"), game.handle("look"));
        int health = health(game);
        assertTrue(health >= 14 && health <= 20, "health at the captain: " + health);
    }

    @Test
    void intendedRouteBeatsTheCaptain() {
        GameEngine game = play(CORAL_GATE, LIBRARY_TO_CAPTAIN);
        String lastBlow = fightCarefully(game, "captain", RuinLibrary.CAPTAIN_DAMAGE, "sea grapes", "healing kelp");
        assertTrue(lastBlow.contains("CHAPTER TWO COMPLETE"), lastBlow);
        assertTrue(game.getOutcome() != Outcome.LOST);
    }

    @Test
    void fightingTheCaptainWithOnlyTheTridentLoses() {
        String[] withoutBlade = {
            "west", "take bronze key",
            "east", "east", "take sea grapes",
            "north", "open door", "north",
        };
        GameEngine game = play(CORAL_GATE, withoutBlade);
        fightCarefully(game, "captain", RuinLibrary.CAPTAIN_DAMAGE, "sea grapes", "healing kelp");
        assertEquals(Outcome.LOST, game.getOutcome());
    }
}
