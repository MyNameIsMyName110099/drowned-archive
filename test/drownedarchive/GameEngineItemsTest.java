package drownedarchive;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import drownedarchive.item.Artifact;
import drownedarchive.item.HealingKelp;
import drownedarchive.item.Key;
import drownedarchive.world.Direction;
import drownedarchive.world.NameSet;
import drownedarchive.world.Ruin;

/* take, use, inventory and journal, played through typed commands. */
class GameEngineItemsTest {

    // Row 0 is north. The way east out of the Vault is sealed with "shell".
    //   [Hall: tablet] [Vault =sealed=>] [Inner]
    //   [Gate: start, key, kelp, statue]
    private GameEngine game;

    @BeforeEach
    void startGame() {
        Ruin ruin = new Ruin("Test Ruin", 2, 3);
        ruin.addChamber(0, 0, "Hall", "A long hall.")
                .addItem(new Artifact(new NameSet("stone tablet", "tablet"), "A cracked tablet.", "They went below."));
        Ruin.Chamber vault = ruin.addChamber(0, 1, "Vault", "A round door.");
        vault.addFeature("door", "A shell-shaped slot.");
        ruin.addChamber(0, 2, "Inner", "The inner vault.");
        vault.sealExit(Direction.EAST, "shell");
        Ruin.Chamber gate = ruin.addChamber(1, 0, "Gate", "A broken gate.");
        gate.addFeature("statue", "A stone guard.");
        gate.addItem(new Key(new NameSet("shell key", "key"), "A key carved from shell.", "shell"));
        gate.addItem(new HealingKelp(new NameSet("healing kelp", "kelp"), "A bundle of green kelp.", 8));
        ruin.setStart(gate);
        game = new GameEngine(ruin);
    }

    @Test
    void lookListsItemsInTheChamber() {
        assertTrue(game.handle("look").contains("You see: shell key, healing kelp."));
    }

    @Test
    void inventoryListsCarriedItemsAlphabetically() {
        game.handle("take key");
        game.handle("take kelp");
        assertTrue(game.handle("inventory").contains("You are carrying: healing kelp, shell key."));
    }

    @Test
    void inventoryOrderDoesNotDependOnPickupOrder() {
        game.handle("take kelp");
        game.handle("take key");
        assertTrue(game.handle("inventory").contains("You are carrying: healing kelp, shell key."));
    }

    @Test
    void takeMovesItemFromChamberToInventory() {
        assertTrue(game.handle("take key").contains("shell key"));
        assertFalse(game.handle("look").contains("shell key"));
        assertTrue(game.handle("inventory").contains("shell key"));
    }

    @Test
    void takeWorksWithFillerWordsAndOtherVerbs() {
        game.handle("grab the kelp");
        assertTrue(game.handle("i").contains("healing kelp"));
    }

    @Test
    void takeSomethingNotHereExplains() {
        String reply = game.handle("take trident");
        assertTrue(reply.contains("trident"));
        assertTrue(reply.contains("no"));
    }

    @Test
    void takeAFeatureSaysItCantBeCarried() {
        assertTrue(game.handle("take statue").contains("can't carry"));
    }

    @Test
    void inventoryWhenEmptySaysSoAndShowsHealth() {
        String reply = game.handle("inventory");
        assertTrue(reply.contains("aren't carrying anything"));
        assertTrue(reply.contains("Health: 20/20"));
    }

    @Test
    void journalStartsEmpty() {
        assertTrue(game.handle("journal").contains("empty"));
    }

    @Test
    void takingAnArtifactWritesItsClueInTheJournal() {
        game.handle("north");
        assertTrue(game.handle("take tablet").contains("journal"));
        String journal = game.handle("j");
        assertTrue(journal.contains("stone tablet"));
        assertTrue(journal.contains("They went below."));
    }

    @Test
    void examineFindsItemOnTheFloor() {
        assertEquals("A key carved from shell.", game.handle("examine key"));
    }

    @Test
    void examineFindsCarriedItem() {
        game.handle("take key");
        game.handle("north");
        assertEquals("A key carved from shell.", game.handle("x shell key"));
    }

    @Test
    void useSomethingNotCarriedExplains() {
        assertTrue(game.handle("use key").contains("aren't carrying"));
    }

    @Test
    void useKelpAtFullHealthKeepsIt() {
        game.handle("take kelp");
        assertTrue(game.handle("use kelp").contains("not hurt"));
        assertTrue(game.handle("inventory").contains("healing kelp"));
    }

    @Test
    void sealedExitIsShownAndBlocksSwimming() {
        game.handle("take key");
        game.handle("north");
        assertTrue(game.handle("east").contains("east (sealed)"));
        String reply = game.handle("east");
        assertTrue(reply.contains("sealed"));
        assertTrue(game.handle("look").contains("Vault"));
    }

    @Test
    void usingTheKeyOpensTheWayThrough() {
        game.handle("take key");
        game.handle("north");
        game.handle("east");
        assertTrue(game.handle("use key").contains("east"));
        assertTrue(game.handle("east").contains("Inner"));
    }

    @Test
    void useKeyOnDoorWorksToo() {
        game.handle("take key");
        game.handle("north");
        game.handle("east");
        game.handle("use the shell key on the door");
        assertTrue(game.handle("east").contains("Inner"));
    }

    @Test
    void useKeyWithTheDoorWorks() {
        game.handle("take key");
        game.handle("north");
        game.handle("east");
        assertTrue(game.handle("use key with door").contains("opens"));
    }

    @Test
    void useKeyInTheSlotWorks() {
        game.handle("take key");
        game.handle("north");
        game.handle("east");
        assertTrue(game.handle("use the key in the slot").contains("opens"));
    }

    @Test
    void useKeyOnWithNothingAfterItStillUsesTheKey() {
        game.handle("take key");
        game.handle("north");
        game.handle("east");
        assertTrue(game.handle("use key on.").contains("opens"));
    }

    @Test
    void inventoryAlwaysPutsHealthOnItsOwnLine() {
        assertTrue(game.handle("i").contains("\nHealth: 20/20"));
        game.handle("take key");
        assertTrue(game.handle("i").contains("\nHealth: 20/20"));
    }

    @Test
    void usingTheKeyInTheWrongPlaceKeepsIt() {
        game.handle("take key");
        assertTrue(game.handle("use key").contains("nothing here"));
        assertTrue(game.handle("inventory").contains("shell key"));
    }

    @Test
    void lookTowardSealedDoorSaysSealed() {
        game.handle("north");
        game.handle("east");
        assertEquals("To the east: a sealed door.", game.handle("look east"));
    }

    @Test
    void openDoorWithKeyUnseals() {
        game.handle("take key");
        game.handle("north");
        game.handle("east");
        assertTrue(game.handle("open door").contains("opens"));
        assertTrue(game.handle("east").contains("== Inner =="));
        assertFalse(game.handle("inventory").contains("shell key"));
    }

    @Test
    void openDoorWithoutKeySaysSealed() {
        game.handle("north");
        game.handle("east");
        assertTrue(game.handle("open door").contains("sealed"));
        assertTrue(game.handle("east").contains("sealed"));
    }

    @Test
    void openSomethingThatIsntADoorKeepsTheKey() {
        game.handle("take key");
        game.handle("north");
        game.handle("east");
        assertEquals("You can't open the chest.", game.handle("open chest"));
        assertTrue(game.handle("inventory").contains("shell key"));
    }

    @Test
    void openNothingHereSaysSo() {
        game.handle("take key");
        assertEquals("There's nothing here to open.", game.handle("open chest"));
        assertTrue(game.handle("inventory").contains("shell key"));
    }

    @Test
    void closeSealedDoorSaysItsAlreadyShut() {
        game.handle("north");
        game.handle("east");
        assertEquals("It's already sealed shut.", game.handle("close door"));
    }

    @Test
    void closeOpenedDoorLeavesTheWayOpen() {
        game.handle("take key");
        game.handle("north");
        game.handle("east");
        game.handle("open door");
        assertTrue(game.handle("close door").contains("worth keeping open"));
        assertTrue(game.handle("east").contains("== Inner =="));
    }

    @Test
    void closeDoorOnTheFarSideOfAnOpenedDoorLeavesItOpen() {
        game.handle("take key");
        game.handle("north");
        game.handle("east");
        game.handle("open door");
        game.handle("east");
        assertTrue(game.handle("close door").contains("worth keeping open"));
    }

    @Test
    void closeDoorsMeansTheSameAsCloseDoor() {
        game.handle("north");
        game.handle("east");
        assertEquals("It's already sealed shut.", game.handle("close doors"));
    }

    @Test
    void closeSomethingHereThatDoesntCloseSaysSo() {
        assertEquals("You can't close the statue.", game.handle("close statue"));
    }

    @Test
    void closeSomethingCarriedThatDoesntCloseSaysSo() {
        game.handle("take kelp");
        assertEquals("You can't close the kelp.", game.handle("close kelp"));
    }

    @Test
    void closeSomethingNotHereSaysSo() {
        assertEquals("There's no \"window\" here to close.", game.handle("Close Window"));
    }

    @Test
    void closeWithoutANounAsksWhat() {
        assertEquals("Close what?", game.handle("close"));
    }
}
