package drownedarchive.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/*
 * The name of something the player can pick up or fight, plus the other words they might
 * type for it ("trident" for "guard's trident"). Items and creatures both use this, so
 * the matching rules only live in one place.
 */
public final class NameSet {
    private final String name;
    private final List<String> all;

    public NameSet(String name, String... aliases) {
        this.name = requireText(name, "name").trim();
        List<String> words = new ArrayList<>();
        words.add(normalise(this.name));
        for (String alias : aliases) {
            String word = normalise(requireText(alias, "alias for '" + this.name + "'"));
            if (words.contains(word)) {
                throw new IllegalArgumentException("'" + this.name + "' lists '" + word + "' twice");
            }
            words.add(word);
        }
        this.all = Collections.unmodifiableList(words);
    }

    /* The name as written, for showing to the player. */
    public String getName() {
        return name;
    }

    /* The main name then the aliases, lower case. */
    public List<String> all() {
        return all;
    }

    public boolean matches(String word) {
        return word != null && all.contains(normalise(word));
    }

    @Override
    public String toString() {
        return name;
    }

    private static String requireText(String text, String what) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Missing " + what);
        }
        return text;
    }

    private static String normalise(String word) {
        return word.trim().toLowerCase(Locale.ROOT);
    }
}
