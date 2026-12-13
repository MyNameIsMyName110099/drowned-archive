package drownedarchive.save;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import drownedarchive.command.CommandParser;

class SaveFileTest {

    @TempDir
    Path folder;

    private Path savePath() {
        return folder.resolve("saves").resolve("test.sav");
    }

    private SaveFile saveFile() {
        return new SaveFile(savePath());
    }

    // Writes a file by hand, the way a damaged or edited save might look.
    private void writeRaw(String... lines) throws IOException {
        Files.createDirectories(savePath().getParent());
        Files.write(savePath(), Arrays.asList(lines), StandardCharsets.UTF_8);
    }

    private static String repeat(char c, int times) {
        char[] chars = new char[times];
        Arrays.fill(chars, c);
        return new String(chars);
    }

    @Test
    void roundTripKeepsCommandsInOrder() throws SaveException {
        List<String> commands = Arrays.asList("north", "take trident", "attack eel");
        saveFile().write(commands);
        assertEquals(commands, saveFile().read());
    }

    @Test
    void emptyHistoryRoundTrips() throws SaveException {
        saveFile().write(Collections.<String>emptyList());
        assertEquals(Collections.emptyList(), saveFile().read());
    }

    @Test
    void createsMissingSavesFolder() throws SaveException {
        assertFalse(Files.exists(savePath().getParent()));
        saveFile().write(Arrays.asList("look"));
        assertTrue(Files.exists(savePath()));
    }

    @Test
    void writeOverwritesOldSave() throws SaveException {
        saveFile().write(Arrays.asList("north", "east"));
        saveFile().write(Arrays.asList("south"));
        assertEquals(Arrays.asList("south"), saveFile().read());
    }

    @Test
    void noTempFileLeftAfterWrite() throws SaveException, IOException {
        saveFile().write(Arrays.asList("north"));
        try (Stream<Path> files = Files.list(savePath().getParent())) {
            assertEquals(1, files.count());
        }
    }

    @Test
    void fileStartsWithHeaderAndVersion() throws SaveException, IOException {
        saveFile().write(Arrays.asList("north"));
        List<String> lines = Files.readAllLines(savePath(), StandardCharsets.UTF_8);
        assertEquals(Arrays.asList(SaveFile.HEADER, "version " + SaveFile.VERSION, "north"), lines);
    }

    @Test
    void writeRejectsALineThatCouldNotBeReadBack() {
        assertThrows(IllegalArgumentException.class, () -> saveFile().write(Arrays.asList("look\nquit")));
        assertThrows(IllegalArgumentException.class,
                () -> saveFile().write(Arrays.asList(repeat('x', CommandParser.MAX_LENGTH + 1))));
    }

    @Test
    void missingFileSaysNoSave() {
        SaveException e = assertThrows(SaveException.class, () -> saveFile().read());
        assertTrue(e.getMessage().contains("no saved game"), e.getMessage());
    }

    @Test
    void emptyFileIsDamaged() throws IOException {
        writeRaw();
        SaveException e = assertThrows(SaveException.class, () -> saveFile().read());
        assertTrue(e.getMessage().contains("damaged"), e.getMessage());
    }

    @Test
    void wrongHeaderIsDamaged() throws IOException {
        writeRaw("SOME OTHER FILE", "version 1", "north");
        SaveException e = assertThrows(SaveException.class, () -> saveFile().read());
        assertTrue(e.getMessage().contains("damaged"), e.getMessage());
    }

    @Test
    void missingOrGarbledVersionIsDamaged() throws IOException {
        writeRaw(SaveFile.HEADER);
        assertTrue(assertThrows(SaveException.class, () -> saveFile().read()).getMessage().contains("damaged"));
        writeRaw(SaveFile.HEADER, "version one", "north");
        assertTrue(assertThrows(SaveException.class, () -> saveFile().read()).getMessage().contains("damaged"));
    }

    @Test
    void olderVersionRejected() throws IOException {
        writeRaw(SaveFile.HEADER, "version " + (SaveFile.VERSION - 1), "north");
        SaveException e = assertThrows(SaveException.class, () -> saveFile().read());
        assertTrue(e.getMessage().contains("different version"), e.getMessage());
    }

    @Test
    void newerVersionRejected() throws IOException {
        writeRaw(SaveFile.HEADER, "version " + (SaveFile.VERSION + 1), "north");
        SaveException e = assertThrows(SaveException.class, () -> saveFile().read());
        assertTrue(e.getMessage().contains("different version"), e.getMessage());
    }

    @Test
    void tooManyLinesRejected() throws IOException {
        List<String> lines = new ArrayList<>(Arrays.asList(SaveFile.HEADER, "version " + SaveFile.VERSION));
        for (int i = 0; i <= SaveFile.MAX_COMMANDS; i++) {
            lines.add("look");
        }
        writeRaw(lines.toArray(new String[0]));
        SaveException e = assertThrows(SaveException.class, () -> saveFile().read());
        assertTrue(e.getMessage().contains("damaged"), e.getMessage());
    }

    @Test
    void exactlyTheMaximumIsFine() throws IOException, SaveException {
        List<String> commands = Collections.nCopies(SaveFile.MAX_COMMANDS, "look");
        saveFile().write(commands);
        assertEquals(SaveFile.MAX_COMMANDS, saveFile().read().size());
    }

    @Test
    void tooManyCommandsRefusedAndOldSaveKept() throws SaveException {
        saveFile().write(Arrays.asList("north"));
        List<String> tooMany = Collections.nCopies(SaveFile.MAX_COMMANDS + 1, "look");
        SaveException e = assertThrows(SaveException.class, () -> saveFile().write(tooMany));
        assertTrue(e.getMessage().contains("too long"), e.getMessage());
        assertEquals(Arrays.asList("north"), saveFile().read());
    }

    @Test
    void overlongLineRejected() throws IOException {
        writeRaw(SaveFile.HEADER, "version " + SaveFile.VERSION, repeat('x', CommandParser.MAX_LENGTH + 1));
        SaveException e = assertThrows(SaveException.class, () -> saveFile().read());
        assertTrue(e.getMessage().contains("damaged"), e.getMessage());
    }

    @Test
    void hugeFileRejectedWithoutReadingIt() throws IOException {
        writeRaw(SaveFile.HEADER, "version " + SaveFile.VERSION, repeat('x', SaveFile.MAX_BYTES));
        SaveException e = assertThrows(SaveException.class, () -> saveFile().read());
        assertTrue(e.getMessage().contains("damaged"), e.getMessage());
    }

    @Test
    void notTextIsDamaged() throws IOException {
        Files.createDirectories(savePath().getParent());
        Files.write(savePath(), new byte[] {(byte) 0xC3, (byte) 0x28, '\n'});
        SaveException e = assertThrows(SaveException.class, () -> saveFile().read());
        assertTrue(e.getMessage().contains("damaged"), e.getMessage());
    }

    @Test
    void directoryAsPathReportsAnError() throws IOException {
        Files.createDirectories(savePath());
        SaveException e = assertThrows(SaveException.class, () -> saveFile().read());
        assertFalse(e.getMessage().isEmpty());
    }
}
