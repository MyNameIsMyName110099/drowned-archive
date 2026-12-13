package drownedarchive.save;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import drownedarchive.command.CommandParser;

/*
 * The save file: a small text file holding every command the player typed. The game has no
 * randomness, so playing the same commands again rebuilds exactly the same game. That keeps
 * the file short, readable, and free of the game's internal details.
 *
 *   THE DROWNED ARCHIVE SAVE
 *   version 2
 *   north
 *   take trident
 *   ...
 *
 * The file can be edited or damaged outside the game, so reading it checks everything and
 * turns any problem into a SaveException with a message for the player, never a crash.
 */
public class SaveFile {
    private static final Logger LOG = LogManager.getLogger(SaveFile.class);

    public static final String HEADER = "THE DROWNED ARCHIVE SAVE";
    // Replaying a save only makes sense on the same ruins, so bump this whenever the story
    // content changes. SaveVersionTest's content hash check is the reminder.
    public static final int VERSION = 2;
    public static final int MAX_COMMANDS = 10000;
    // Generous for MAX_COMMANDS full-length lines, small enough to never be a memory problem.
    static final int MAX_BYTES = (MAX_COMMANDS + 2) * (CommandParser.MAX_LENGTH * 4 + 2);

    private static final String VERSION_PREFIX = "version ";
    private static final String DAMAGED = "The saved game is damaged and can't be loaded.";

    private final Path path;

    public SaveFile(Path path) {
        this.path = Objects.requireNonNull(path, "path");
    }

    /*
     * Writes to a temporary file first and then moves it into place, so a save that fails
     * halfway (disk full, game closed) leaves the old save as it was.
     */
    public void write(List<String> commands) throws SaveException {
        // Checked before touching the file: a save that couldn't be loaded must not replace one that can.
        if (commands.size() > MAX_COMMANDS) {
            throw new SaveException("This dive is too long to save (over " + MAX_COMMANDS + " commands).");
        }
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        lines.add(VERSION_PREFIX + VERSION);
        for (String command : commands) {
            if (command.contains("\n") || command.contains("\r") || command.length() > CommandParser.MAX_LENGTH) {
                throw new IllegalArgumentException("Can't save a command that couldn't be read back: " + command);
            }
            lines.add(command);
        }
        Path temp = path.resolveSibling(path.getFileName() + ".tmp");
        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            Files.write(temp, lines, StandardCharsets.UTF_8);
            moveIntoPlace(temp);
        } catch (IOException e) {
            deleteQuietly(temp);
            throw new SaveException("The game couldn't be saved: " + e.getMessage(), e);
        }
    }

    public List<String> read() throws SaveException {
        try {
            if (Files.size(path) > MAX_BYTES) {
                throw new SaveException(DAMAGED);
            }
            try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                if (!HEADER.equals(reader.readLine())) {
                    throw new SaveException(DAMAGED);
                }
                requireThisVersion(reader.readLine());
                return Collections.unmodifiableList(readCommands(reader));
            }
        } catch (NoSuchFileException e) {
            throw new SaveException("There's no saved game yet. Type 'save' to make one.", e);
        } catch (CharacterCodingException e) {
            throw new SaveException(DAMAGED, e);
        } catch (IOException e) {
            throw new SaveException("The saved game couldn't be read: " + e.getMessage(), e);
        }
    }

    private static void requireThisVersion(String line) throws SaveException {
        if (line == null || !line.startsWith(VERSION_PREFIX)) {
            throw new SaveException(DAMAGED);
        }
        int version;
        try {
            version = Integer.parseInt(line.substring(VERSION_PREFIX.length()));
        } catch (NumberFormatException e) {
            throw new SaveException(DAMAGED, e);
        }
        if (version != VERSION) {
            throw new SaveException("That save is from a different version of the game and can't be loaded.");
        }
    }

    private static List<String> readCommands(BufferedReader reader) throws IOException, SaveException {
        List<String> commands = new ArrayList<>();
        for (String line = reader.readLine(); line != null; line = reader.readLine()) {
            if (commands.size() == MAX_COMMANDS || line.length() > CommandParser.MAX_LENGTH) {
                throw new SaveException(DAMAGED);
            }
            commands.add(line);
        }
        return commands;
    }

    private void moveIntoPlace(Path temp) throws IOException {
        try {
            Files.move(temp, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    // Cleanup after a failed save; the original failure is the one worth reporting.
    private static void deleteQuietly(Path temp) {
        try {
            Files.deleteIfExists(temp);
        } catch (IOException e) {
            // Harmless: the next save overwrites the temp file. Logged so it isn't invisible.
            LOG.warn("Couldn't remove the temporary save file {}", temp, e);
        }
    }
}
