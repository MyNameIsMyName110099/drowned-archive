package drownedarchive.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import drownedarchive.character.Creature;
import drownedarchive.item.Item;

/*
 * A ruin is one level of the game: a grid of chambers stored in a 2D array.
 * Row 0 is the north edge. Empty spots in the grid (null) are solid rock.
 *
 * The content in RuinLibrary is typed by hand, so every method here refuses bad
 * input straight away. A mistake shows up when the ruin is built, not halfway
 * through a playthrough.
 */
public class Ruin {
    private final String name;
    private final Chamber[][] chambers;
    private Chamber start;
    private String chapterEnd;
    private String arrival;
    private String everyClueEnding;
    // 0 means the ruin is lit.
    private int darknessDamage;

    public Ruin(String name, int rows, int cols) {
        if (rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException("A ruin needs at least one row and column, got " + rows + "x" + cols);
        }
        this.name = requireText(name, "ruin name");
        this.chambers = new Chamber[rows][cols];
    }

    public String getName() {
        return name;
    }

    public Chamber addChamber(int row, int col, String title, String description) {
        if (!isInside(row, col)) {
            throw new IllegalArgumentException("(" + row + ", " + col + ") is outside " + name);
        }
        if (chambers[row][col] != null) {
            throw new IllegalStateException("There is already a chamber at (" + row + ", " + col + ") in " + name);
        }
        Chamber chamber = new Chamber(row, col, requireText(title, "chamber title"),
                requireText(description, "chamber description"));
        chambers[row][col] = chamber;
        return chamber;
    }

    public void setStart(Chamber chamber) {
        if (chamber.owner() != this) {
            throw new IllegalArgumentException(chamber + " is not part of " + name);
        }
        if (start != null) {
            throw new IllegalStateException(name + " already starts at " + start);
        }
        start = chamber;
    }

    public Chamber getStart() {
        if (start == null) {
            throw new IllegalStateException(name + " has no starting chamber");
        }
        return start;
    }

    /* What the game says once this ruin's boss falls. For the last ruin, this is the ending. */
    public void setChapterEnd(String text) {
        if (chapterEnd != null) {
            throw new IllegalStateException(name + " already has a chapter end");
        }
        chapterEnd = requireText(text, "chapter end for " + name);
    }

    public Optional<String> getChapterEnd() {
        return Optional.ofNullable(chapterEnd);
    }

    /* What the game says as the player arrives from the ruin before. The first ruin has the intro instead. */
    public void setArrival(String text) {
        if (arrival != null) {
            throw new IllegalStateException(name + " already has an arrival");
        }
        arrival = requireText(text, "arrival for " + name);
    }

    public Optional<String> getArrival() {
        return Optional.ofNullable(arrival);
    }

    /* Added after the last ruin's chapter end for a player who found every artifact. */
    public void setEveryClueEnding(String text) {
        if (everyClueEnding != null) {
            throw new IllegalStateException(name + " already has an every-clue ending");
        }
        everyClueEnding = requireText(text, "every-clue ending for " + name);
    }

    public Optional<String> getEveryClueEnding() {
        return Optional.ofNullable(everyClueEnding);
    }

    /* A dark ruin hurts every swim made without a lit lantern. */
    public void setDarkness(int damagePerSwim) {
        if (darknessDamage != 0) {
            throw new IllegalStateException(name + " is already dark");
        }
        if (damagePerSwim <= 0) {
            throw new IllegalArgumentException("Darkness in " + name + " needs positive damage, got " + damagePerSwim);
        }
        darknessDamage = damagePerSwim;
    }

    public boolean isDark() {
        return darknessDamage > 0;
    }

    public int getDarknessDamage() {
        return darknessDamage;
    }

    /* The bosses in this ruin that are still alive. A finished ruin has none. */
    public List<Creature> guardians() {
        List<Creature> found = new ArrayList<>();
        for (Chamber chamber : allChambers()) {
            if (chamber.creature().isPresent() && chamber.creature().get().isRuinGuardian()) {
                found.add(chamber.creature().get());
            }
        }
        return Collections.unmodifiableList(found);
    }

    /* Every chamber in the ruin, row by row. Handy for checking the map is complete. */
    public List<Chamber> allChambers() {
        List<Chamber> all = new ArrayList<>();
        for (Chamber[] row : chambers) {
            for (Chamber chamber : row) {
                if (chamber != null) {
                    all.add(chamber);
                }
            }
        }
        return Collections.unmodifiableList(all);
    }

    private boolean isInside(int row, int col) {
        return row >= 0 && row < chambers.length && col >= 0 && col < chambers[row].length;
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

    /*
     * Chamber is an inner class because a chamber only exists as part of a ruin,
     * and it needs the ruin's grid to find its neighbours.
     */
    public class Chamber {
        private final int row;
        private final int col;
        private final String title;
        private final String description;
        // Every name the player could type (main names and aliases) maps to the text.
        private final Map<String, String> featureText = new HashMap<>();
        // Main names only, in the order added, so "look" lists them naturally.
        private final List<String> featureNames = new ArrayList<>();
        private final List<Item> items = new ArrayList<>();
        private final Map<Direction, String> seals = new EnumMap<>(Direction.class);
        private Creature creature;

        private Chamber(int row, int col, String title, String description) {
            this.row = row;
            this.col = col;
            this.title = title;
            this.description = description;
        }

        public String getTitle() {
            return title;
        }

        public String getDescription() {
            return description;
        }

        /*
         * Aliases let the player type "tablet" for "tablets" - people don't think about
         * whether the room said singular or plural.
         */
        public void addFeature(String featureName, String text, String... aliases) {
            String mainName = normalise(requireText(featureName, "feature name"));
            requireText(text, "text for feature '" + featureName + "'");
            List<String> allNames = new ArrayList<>();
            allNames.add(mainName);
            for (String alias : aliases) {
                allNames.add(normalise(requireText(alias, "alias for '" + featureName + "'")));
            }
            for (String each : allNames) {
                requireUnusedName(each);
            }
            for (String each : allNames) {
                featureText.put(each, text);
            }
            featureNames.add(mainName);
        }

        public Optional<String> feature(String featureName) {
            if (featureName == null) {
                return Optional.empty();
            }
            return Optional.ofNullable(featureText.get(normalise(featureName)));
        }

        public List<String> featureNames() {
            return Collections.unmodifiableList(featureNames);
        }

        public void addItem(Item item) {
            for (String each : item.getNames().all()) {
                requireUnusedName(each);
            }
            items.add(item);
        }

        /* Looks without picking up, for examining something on the floor. */
        public Optional<Item> findItem(String itemName) {
            for (Item item : items) {
                if (item.matches(itemName)) {
                    return Optional.of(item);
                }
            }
            return Optional.empty();
        }

        public Optional<Item> takeItem(String itemName) {
            Optional<Item> found = findItem(itemName);
            if (found.isPresent()) {
                items.remove(found.get());
            }
            return found;
        }

        public List<Item> items() {
            return Collections.unmodifiableList(items);
        }

        /* One creature per chamber at most, so "attack" never has to ask which one. */
        public void setCreature(Creature newCreature) {
            if (creature != null) {
                throw new IllegalStateException(title + " already has " + creature);
            }
            for (String each : newCreature.getNames().all()) {
                requireUnusedName(each);
            }
            creature = newCreature;
        }

        public Optional<Creature> creature() {
            return Optional.ofNullable(creature);
        }

        public void removeCreature() {
            creature = null;
        }

        // One name can't mean two things in a chamber, or "examine key" would be a guess.
        private void requireUnusedName(String word) {
            if (featureText.containsKey(word) || findItem(word).isPresent()
                    || (creature != null && creature.matches(word))) {
                throw new IllegalStateException(title + " already has something called '" + word + "'");
            }
        }

        /*
         * A sealed exit still shows on the map, but can't be swum through until unsealed.
         * A seal is a door between two chambers, so both sides are sealed and opened together.
         */
        public void sealExit(Direction direction, String sealId) {
            Optional<Chamber> other = neighbour(direction);
            if (!other.isPresent()) {
                throw new IllegalArgumentException(title + " has no exit " + direction + " to seal");
            }
            if (seals.containsKey(direction)) {
                throw new IllegalStateException(title + " is already sealed " + direction);
            }
            String id = requireText(sealId, "seal id");
            seals.put(direction, id);
            other.get().seals.put(direction.opposite(), id);
        }

        public boolean isSealed(Direction direction) {
            return seals.containsKey(direction);
        }

        public boolean hasSeal(String sealId) {
            return seals.containsValue(sealId);
        }

        public boolean hasAnySeal() {
            return !seals.isEmpty();
        }

        /* Opens the seal with this id, if there is one here, and says which way it was. */
        public Optional<Direction> unseal(String sealId) {
            for (Map.Entry<Direction, String> seal : seals.entrySet()) {
                if (seal.getValue().equals(sealId)) {
                    Direction direction = seal.getKey();
                    seals.remove(direction);
                    neighbour(direction).ifPresent(other -> other.seals.remove(direction.opposite()));
                    return Optional.of(direction);
                }
            }
            return Optional.empty();
        }

        // Empty when there's a wall (edge of the grid) or solid rock that way.
        public Optional<Chamber> neighbour(Direction direction) {
            int r = row + direction.getRowChange();
            int c = col + direction.getColChange();
            return isInside(r, c) ? Optional.ofNullable(chambers[r][c]) : Optional.empty();
        }

        public List<Direction> exits() {
            List<Direction> open = new ArrayList<>();
            for (Direction direction : Direction.values()) {
                if (neighbour(direction).isPresent()) {
                    open.add(direction);
                }
            }
            return Collections.unmodifiableList(open);
        }

        @Override
        public String toString() {
            return Ruin.this.name + " [" + row + "," + col + "]: " + title;
        }

        private Ruin owner() {
            return Ruin.this;
        }
    }
}
