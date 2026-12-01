package drownedarchive.character;

/* One clue in the journal: what it came from, and what it says. */
public final class JournalEntry {
    private final String title;
    private final String clue;

    JournalEntry(String title, String clue) {
        this.title = title;
        this.clue = clue;
    }

    public String getTitle() {
        return title;
    }

    public String getClue() {
        return clue;
    }
}
