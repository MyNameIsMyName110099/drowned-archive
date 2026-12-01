package drownedarchive.character;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/*
 * The archaeologist's notes: every clue found so far, in the order it was found.
 * This is how the story of the corruption builds up as the player explores.
 */
public class Journal {
    private final List<JournalEntry> entries = new ArrayList<>();

    /* Returns false if this exact clue was already written down. */
    public boolean record(String title, String clue) {
        requireText(title, "journal title");
        requireText(clue, "clue for '" + title + "'");
        for (JournalEntry entry : entries) {
            if (entry.getTitle().equals(title) && entry.getClue().equals(clue)) {
                return false;
            }
        }
        entries.add(new JournalEntry(title, clue));
        return true;
    }

    public List<JournalEntry> entries() {
        return Collections.unmodifiableList(entries);
    }

    public boolean isEmpty() {
        return entries.isEmpty();
    }

    private static void requireText(String text, String what) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Missing " + what);
        }
    }
}
