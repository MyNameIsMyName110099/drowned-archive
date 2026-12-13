package drownedarchive;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import drownedarchive.save.SaveFile;
import drownedarchive.world.RuinLibrary;

/* save and load, played through typed commands on the real campaign. */
class GameEngineSaveTest {

    @TempDir
    Path folder;

    private Path savePath;
    private GameEngine game;

    @BeforeEach
    void startGame() {
        savePath = folder.resolve("test.sav");
        game = newGame();
    }

    private GameEngine newGame() {
        return new GameEngine(RuinLibrary::campaign, new SaveFile(savePath));
    }

    private void play(GameEngine engine, String... commands) {
        for (String command : commands) {
            engine.handle(command);
        }
    }

    private void writeSave(String... commands) throws IOException {
        List<String> lines = new ArrayList<>(Arrays.asList(SaveFile.HEADER, "version " + SaveFile.VERSION));
        lines.addAll(Arrays.asList(commands));
        Files.write(savePath, lines, StandardCharsets.UTF_8);
    }

    // The Coral Gate's intended route, ending with the warrior's defeat.
    private static final String[] CORAL_GATE = {
        "north", "take trident", "east", "take shell key", "take healing kelp",
        "west", "north", "attack eel", "attack eel", "take sigil", "west", "take tablet",
        "east", "east", "use key", "east",
        "attack warrior", "attack warrior", "attack warrior", "attack warrior",
    };

    @Test
    void saveThenLoadRestoresLocation() {
        play(game, "north", "east");
        assertTrue(game.handle("save").contains("saved"));
        GameEngine later = newGame();
        String reply = later.handle("load");
        assertTrue(reply.contains("== Shrine of the Tide =="), reply);
    }

    @Test
    void restoresInventoryAndJournal() {
        play(game, "north", "take trident", "north", "west", "take tablet", "save");
        GameEngine later = newGame();
        later.handle("load");
        assertTrue(later.handle("inventory").contains("guard's trident"));
        assertTrue(later.handle("journal").contains("unbroken tablet"));
    }

    @Test
    void restoresDefeatedCreaturesAndOpenedDoors() {
        play(game, "north", "take trident", "east", "take key", "west", "north",
                "attack eel", "attack eel", "east", "use key", "save");
        GameEngine later = newGame();
        later.handle("load");
        assertFalse(later.handle("west").contains("Danger"));
        later.handle("east");
        assertTrue(later.handle("east").contains("== Inner Vault =="));
    }

    @Test
    void restoresHealth() {
        play(game, "north", "north", "attack eel", "save");
        GameEngine later = newGame();
        later.handle("load");
        assertTrue(later.handle("inventory").contains("Health: 18/20"));
    }

    @Test
    void restoresRuinNumber() {
        play(game, CORAL_GATE);
        game.handle("save");
        GameEngine later = newGame();
        assertTrue(later.handle("load").contains("== Foot of the Stair =="));
    }

    @Test
    void loadReplacesTheCurrentGame() {
        play(game, "north", "save", "south", "south");
        assertTrue(game.handle("load").contains("== Drowned Courtyard =="));
        assertTrue(game.handle("look").contains("== Drowned Courtyard =="));
    }

    @Test
    void loadWithNoSaveSaysSo() {
        assertTrue(game.handle("load").contains("no saved game"));
        assertTrue(game.handle("look").contains("== The Coral Gate =="));
    }

    // A save is only ever written with commands that change the game, so these mean tampering.
    // "load" inside a save would otherwise load itself forever.
    @Test
    void saveContainingLoadLineIsRejected() throws IOException {
        writeSave("north", "load");
        assertTrue(game.handle("load").contains("damaged"));
        assertTrue(game.handle("look").contains("== The Coral Gate =="));
    }

    @Test
    void saveContainingSaveLineIsRejectedAndFileUntouched() throws IOException {
        writeSave("north", "save", "east");
        byte[] before = Files.readAllBytes(savePath);
        assertTrue(game.handle("load").contains("damaged"));
        assertTrue(Arrays.equals(before, Files.readAllBytes(savePath)));
    }

    @Test
    void saveContainingQuitOrHelpIsRejected() throws IOException {
        writeSave("north", "quit");
        assertTrue(game.handle("load").contains("damaged"));
        writeSave("help");
        assertTrue(game.handle("load").contains("damaged"));
    }

    @Test
    void saveContainingNonsenseIsRejected() throws IOException {
        writeSave("north", "dance wildly");
        assertTrue(game.handle("load").contains("damaged"));
    }

    @Test
    void linesAfterTheGameEndsAreRejected() throws IOException {
        // Fighting the warrior bare-handed loses on the 4th blow; the 5th line comes after the end.
        writeSave("north", "east", "take key", "north", "use key", "east",
                "attack warrior", "attack warrior", "attack warrior", "attack warrior", "attack warrior");
        assertTrue(game.handle("load").contains("damaged"));
        assertTrue(game.isRunning());
    }

    @Test
    void saveThatEndsTheGameIsRejected() throws IOException {
        writeSave("north", "east", "take key", "north", "use key", "east",
                "attack warrior", "attack warrior", "attack warrior", "attack warrior");
        assertTrue(game.handle("load").contains("damaged"));
        assertTrue(game.isRunning());
        assertTrue(game.handle("look").contains("== The Coral Gate =="));
    }

    @Test
    void rejectedLoadLeavesTheGameAsItWas() throws IOException {
        play(game, "north", "take trident");
        writeSave("load");
        game.handle("load");
        assertTrue(game.handle("look").contains("== Drowned Courtyard =="));
        assertTrue(game.handle("inventory").contains("guard's trident"));
    }

    @Test
    void saveAndLoadAreNotRecorded() throws IOException {
        play(game, "north", "help", "save", "inventory", "save");
        List<String> saved = Files.readAllLines(savePath, StandardCharsets.UTF_8);
        assertEquals(Arrays.asList("north", "inventory"), saved.subList(2, saved.size()));
    }

    @Test
    void misunderstoodCommandsAreNotRecorded() throws IOException {
        play(game, "north", "dance", "save");
        List<String> saved = Files.readAllLines(savePath, StandardCharsets.UTF_8);
        assertEquals(Arrays.asList("north"), saved.subList(2, saved.size()));
    }

    @Test
    void overlongCommandRefusedAndNotRecorded() throws IOException {
        char[] word = new char[300];
        Arrays.fill(word, 'x');
        String reply = game.handle("examine " + new String(word));
        assertTrue(reply.contains("too long"), reply);
        game.handle("save");
        assertEquals(2, Files.readAllLines(savePath, StandardCharsets.UTF_8).size());
    }

    @Test
    void commandWithALineBreakInsideStillSavesAndLoads() {
        play(game, "north", "take\ntrident", "save");
        GameEngine later = newGame();
        later.handle("load");
        assertTrue(later.handle("inventory").contains("guard's trident"));
    }

    @Test
    void savingIsLogged() throws IOException {
        String log = TestLog.writtenDuring(() -> game.handle("save"));
        assertTrue(log.contains("Saved"), log);
    }

    @Test
    void failedLoadIsLogged() throws IOException {
        writeSave("load");
        String log = TestLog.writtenDuring(() -> game.handle("load"));
        assertTrue(log.contains("WARN"), log);
    }

    @Test
    void gameWithoutASaveFileCantSave() {
        GameEngine unsaved = new GameEngine(RuinLibrary.coralGate());
        assertTrue(unsaved.handle("save").contains("can't be saved"));
        assertTrue(unsaved.handle("load").contains("can't be saved"));
    }

    @Test
    void helpListsSaveAndLoad() {
        String help = game.handle("help");
        assertTrue(help.contains("save"), help);
        assertTrue(help.contains("load"), help);
    }
}
