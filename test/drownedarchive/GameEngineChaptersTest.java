package drownedarchive;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import drownedarchive.character.CorruptedWarrior;
import drownedarchive.world.NameSet;
import drownedarchive.world.Ruin;

/* Moving from one ruin to the next when its boss falls, and winning in the last one. */
class GameEngineChaptersTest {

    // Each ruin is [Gate: start] [Lair: boss]. The player fights unarmed (1 damage).
    static Ruin ruin(String name, String bossName, int bossHealth, int bossDamage) {
        Ruin ruin = new Ruin(name, 1, 2);
        ruin.setStart(ruin.addChamber(0, 0, name + " Gate", "The way into " + name + "."));
        ruin.addChamber(0, 1, name + " Lair", "A lair.").setCreature(new CorruptedWarrior(
                new NameSet(bossName), "A twisted guard.", bossHealth, bossDamage, bossName + " falls silent."));
        ruin.setChapterEnd(name + " is quiet now.");
        return ruin;
    }

    // The warrior takes two hits and lands one (5 damage); the captain falls to one hit.
    static List<Ruin> twoRuins() {
        Ruin second = ruin("Deep Ruin", "captain", 1, 5);
        second.setArrival("You swim down the stair into the deep.");
        return Arrays.asList(ruin("Upper Ruin", "warrior", 2, 5), second);
    }

    private GameEngine game;

    @BeforeEach
    void startGame() {
        game = new GameEngine(GameEngineChaptersTest::twoRuins);
    }

    private String beatFirstBoss() {
        game.handle("east");
        game.handle("attack warrior");
        return game.handle("attack warrior");
    }

    @Test
    void introNamesFirstRuin() {
        assertTrue(game.intro().contains("Upper Ruin"), game.intro());
    }

    @Test
    void beatingFirstGuardianMovesToSecondRuin() {
        beatFirstBoss();
        assertTrue(game.handle("look").contains("== Deep Ruin Gate =="));
    }

    @Test
    void transitionShowsLastWordsChapterEndArrivalAndChamber() {
        String reply = beatFirstBoss();
        int lastWords = reply.indexOf("warrior falls silent.");
        int chapterEnd = reply.indexOf("Upper Ruin is quiet now.");
        int arrival = reply.indexOf("You swim down the stair into the deep.");
        int chamber = reply.indexOf("== Deep Ruin Gate ==");
        assertTrue(lastWords >= 0 && lastWords < chapterEnd && chapterEnd < arrival && arrival < chamber, reply);
    }

    @Test
    void transitionKeepsPlaying() {
        beatFirstBoss();
        assertEquals(Outcome.PLAYING, game.getOutcome());
    }

    @Test
    void healthIsFullInNewRuin() {
        game.handle("east");
        assertTrue(game.handle("attack warrior").contains("Health: 15/20"));
        game.handle("attack warrior");
        assertTrue(game.handle("inventory").contains("Health: 20/20"));
    }

    @Test
    void beatingFinalGuardianWinsWithItsChapterEnd() {
        beatFirstBoss();
        game.handle("east");
        String reply = game.handle("attack captain");
        assertEquals(Outcome.WON, game.getOutcome());
        assertTrue(reply.contains("captain falls silent."), reply);
        assertTrue(reply.contains("Deep Ruin is quiet now."), reply);
    }

    @Test
    void losingInSecondRuinLoses() {
        game = new GameEngine(() -> Arrays.asList(
                ruin("Upper Ruin", "warrior", 2, 5), ruin("Deep Ruin", "brute", 50, 30)));
        beatFirstBoss();
        game.handle("east");
        String reply = game.handle("attack brute");
        assertEquals(Outcome.LOST, game.getOutcome());
        assertTrue(reply.contains("GAME OVER"), reply);
    }
}
