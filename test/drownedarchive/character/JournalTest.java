package drownedarchive.character;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class JournalTest {

    private final Journal journal = new Journal();

    @Test
    void startsEmpty() {
        assertTrue(journal.isEmpty());
        assertTrue(journal.entries().isEmpty());
    }

    @Test
    void keepsEntriesInTheOrderTheyWereFound() {
        journal.record("tablet", "The warriors went down.");
        journal.record("sigil", "Sworn to guard.");
        assertEquals("tablet", journal.entries().get(0).getTitle());
        assertEquals("Sworn to guard.", journal.entries().get(1).getClue());
    }

    @Test
    void recordingTheSameClueTwiceKeepsOneEntry() {
        assertTrue(journal.record("tablet", "The warriors went down."));
        assertFalse(journal.record("tablet", "The warriors went down."));
        assertEquals(1, journal.entries().size());
    }

    @Test
    void sameTitleWithADifferentClueIsStillRecorded() {
        journal.record("tablet", "The warriors went down.");
        assertTrue(journal.record("tablet", "They did not come back."));
        assertEquals(2, journal.entries().size());
    }

    @Test
    void entriesCannotBeChangedByCaller() {
        journal.record("tablet", "clue");
        assertThrows(UnsupportedOperationException.class, () -> journal.entries().clear());
    }

    @Test
    void rejectsMissingTitleOrClue() {
        assertThrows(IllegalArgumentException.class, () -> journal.record(" ", "clue"));
        assertThrows(IllegalArgumentException.class, () -> journal.record("tablet", null));
    }
}
