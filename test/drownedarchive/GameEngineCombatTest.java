package drownedarchive;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import drownedarchive.character.CorruptedWarrior;
import drownedarchive.character.Mastermind;
import drownedarchive.character.SeaCreature;
import drownedarchive.item.Artifact;
import drownedarchive.item.Weapon;
import drownedarchive.world.NameSet;
import drownedarchive.world.Ruin;

/* Fighting, and how the game ends. Damage is fixed, so every number here is exact. */
class GameEngineCombatTest {

    // Row 0 is north.
    //   [Den: eel 6hp/2dmg, pearl] [Lair: warrior 8hp/5dmg]
    //   [Gate: start, trident 4dmg]
    private GameEngine game;

    @BeforeEach
    void startGame() {
        Ruin ruin = new Ruin("Test Ruin", 2, 2);
        Ruin.Chamber den = ruin.addChamber(0, 0, "Den", "A dark den.");
        den.setCreature(new SeaCreature(new NameSet("corrupted eel", "eel"), "A black eel.", 6, 2));
        den.addItem(new Artifact(new NameSet("black pearl", "pearl"), "A black pearl.", "It hums."));
        ruin.addChamber(0, 1, "Lair", "A warrior's lair.").setCreature(new CorruptedWarrior(
                new NameSet("corrupted warrior", "warrior"), "A twisted guard.", 8, 5, "\"Go deeper,\" she whispers."));
        Ruin.Chamber gate = ruin.addChamber(1, 0, "Gate", "A broken gate.");
        gate.addItem(new Weapon(new NameSet("trident"), "A trident.", 4));
        ruin.setStart(gate);
        ruin.setChapterEnd("*** CHAPTER ONE COMPLETE ***");
        game = new GameEngine(ruin);
    }

    private void armAndGoToDen() {
        game.handle("take trident");
        game.handle("north");
    }

    @Test
    void gameStartsInPlay() {
        assertEquals(Outcome.PLAYING, game.getOutcome());
    }

    @Test
    void lookWarnsAboutACreature() {
        assertTrue(game.handle("north").contains("corrupted eel"));
        assertTrue(game.handle("look").contains("Danger"));
    }

    @Test
    void examineDescribesTheCreature() {
        game.handle("north");
        assertEquals("A black eel.", game.handle("examine eel"));
    }

    @Test
    void attackHurtsTheCreatureAndItStrikesBack() {
        game.handle("north");
        String reply = game.handle("attack eel");
        assertTrue(reply.contains("corrupted eel: 5/6"), reply);
        assertTrue(reply.contains("Health: 18/20"), reply);
    }

    @Test
    void creatureKilledByYourHitDoesNotStrikeBack() {
        armAndGoToDen();
        game.handle("attack eel");
        String reply = game.handle("hit the eel");
        assertTrue(reply.contains("sinks into the dark"), reply);
        assertTrue(game.handle("i").contains("Health: 18/20"));
    }

    @Test
    void defeatedCreatureIsGoneFromTheChamber() {
        armAndGoToDen();
        game.handle("attack eel");
        game.handle("attack eel");
        assertFalse(game.handle("look").contains("Danger"));
        assertTrue(game.handle("attack eel").contains("no \"eel\""));
    }

    @Test
    void attackingSomethingNotHereExplains() {
        String reply = game.handle("attack shark");
        assertTrue(reply.contains("shark"));
        assertTrue(reply.contains("no"));
    }

    @Test
    void takingACreatureSaysYouCantCarryIt() {
        game.handle("north");
        assertTrue(game.handle("take eel").contains("can't carry the corrupted eel"));
    }

    @Test
    void endOfInputCountsAsQuitting() throws IOException {
        game.run(new BufferedReader(new StringReader("")), new PrintStream(new ByteArrayOutputStream(), true));
        assertEquals(Outcome.QUIT, game.getOutcome());
        assertFalse(game.isRunning());
    }

    @Test
    void creatureBlocksTakingItemsWhileAlive() {
        game.handle("north");
        assertTrue(game.handle("take pearl").contains("won't let you"));
        assertTrue(game.handle("i").contains("aren't carrying anything"));
    }

    @Test
    void itemsCanBeTakenOnceTheCreatureIsBeaten() {
        armAndGoToDen();
        game.handle("attack eel");
        game.handle("attack eel");
        assertTrue(game.handle("take pearl").contains("black pearl"));
    }

    @Test
    void youCanAlwaysSwimAwayFromACreature() {
        game.handle("north");
        assertTrue(game.handle("south").contains("Gate"));
    }

    @Test
    void defeatingTheRuinGuardianWinsTheGame() {
        armAndGoToDen();
        game.handle("east");
        game.handle("attack warrior");
        String reply = game.handle("attack warrior");
        assertEquals(Outcome.WON, game.getOutcome());
        assertFalse(game.isRunning());
        assertTrue(reply.contains("\"Go deeper,\" she whispers."), reply);
        assertTrue(reply.contains("CHAPTER ONE COMPLETE"), reply);
    }

    @Test
    void runningOutOfHealthLosesTheGame() {
        game.handle("north");
        game.handle("east");
        String reply = "";
        for (int i = 0; i < 4; i++) {
            reply = game.handle("attack warrior");
        }
        assertEquals(Outcome.LOST, game.getOutcome());
        assertFalse(game.isRunning());
        assertTrue(reply.contains("Health: 0/20"), reply);
        assertTrue(reply.contains("GAME OVER"), reply);
    }

    @Test
    void quittingEndsWithQuitOutcome() {
        game.handle("quit");
        assertEquals(Outcome.QUIT, game.getOutcome());
    }

    @Test
    void noCommandsAfterTheGameIsWon() {
        armAndGoToDen();
        game.handle("east");
        game.handle("attack warrior");
        game.handle("attack warrior");
        assertThrows(IllegalStateException.class, () -> game.handle("look"));
    }

    @Test
    void winAndLossAreLogged() throws IOException {
        armAndGoToDen();
        game.handle("east");
        game.handle("attack warrior");
        String log = TestLog.writtenDuring(() -> game.handle("attack warrior"));
        assertTrue(log.contains("Game won"), log);
    }

    // [Gate: start, broken seal] [Vault: archivist 2hp/8dmg, warded unless you carry the seal]
    private static GameEngine mastermindGame() {
        Ruin ruin = new Ruin("Deep Vault", 1, 2);
        Ruin.Chamber gate = ruin.addChamber(0, 0, "Gate", "A gate.");
        gate.addItem(new Artifact(new NameSet("broken seal", "seal"), "Half a seal.", "It once held her."));
        ruin.addChamber(0, 1, "Vault", "A vault.").setCreature(new Mastermind(new NameSet("archivist"),
                "A pale figure.", 2, 8, "She crumbles.", "broken seal", "Your strike passes through her like smoke."));
        ruin.setStart(gate);
        ruin.setChapterEnd("THE END");
        return new GameEngine(ruin);
    }

    @Test
    void wardedStrikeDealsNoDamage() {
        GameEngine warded = mastermindGame();
        warded.handle("east");
        String reply = warded.handle("attack archivist");
        assertTrue(reply.contains("like smoke"), reply);
        assertTrue(reply.contains("archivist: 2/2"), reply);
    }

    @Test
    void wardedStrikeStillGetsHitBack() {
        GameEngine warded = mastermindGame();
        warded.handle("east");
        assertTrue(warded.handle("attack archivist").contains("Health: 12/20"));
    }

    @Test
    void wardedStrikeCanStillKillYou() {
        GameEngine warded = mastermindGame();
        warded.handle("east");
        warded.handle("attack archivist");
        warded.handle("attack archivist");
        assertTrue(warded.handle("attack archivist").contains("GAME OVER"));
        assertEquals(Outcome.LOST, warded.getOutcome());
    }

    @Test
    void carryingTheWardBreakerLetsYouWin() {
        GameEngine game = mastermindGame();
        game.handle("take seal");
        game.handle("east");
        game.handle("attack archivist");
        assertTrue(game.handle("attack archivist").contains("THE END"));
        assertEquals(Outcome.WON, game.getOutcome());
    }

    @Test
    void runStopsReadingInputOnceTheGameIsWon() throws IOException {
        String script = "take trident\nnorth\neast\nattack warrior\nattack warrior\nlook\n";
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        game.run(new BufferedReader(new StringReader(script)), new PrintStream(bytes, true));
        String output = bytes.toString();
        assertTrue(output.contains("CHAPTER ONE COMPLETE"), output);
        assertFalse(output.contains("== Lair ==\nA warrior's lair.\nExits"), "kept going after the win");
    }
}
