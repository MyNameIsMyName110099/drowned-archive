package drownedarchive.character;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import drownedarchive.item.Item;
import drownedarchive.world.Ruin;

/** The mermaid archaeologist: where they are, how hurt they are, and what they carry. */
public class Player extends Combatant {
    public static final int MAX_HEALTH = 20;
    public static final int UNARMED_DAMAGE = 1;

    private final Inventory inventory = new Inventory();
    private final Journal journal = new Journal();
    private Ruin.Chamber location;

    public Player(Ruin.Chamber start) {
        super("you", MAX_HEALTH);
        this.location = Objects.requireNonNull(start, "start");
    }

    public Ruin.Chamber getLocation() {
        return location;
    }

    public void moveTo(Ruin.Chamber chamber) {
        this.location = Objects.requireNonNull(chamber, "chamber");
    }

    /* Picking something up goes through here so an artifact's clue reaches the journal. */
    public void take(Item item) {
        inventory.add(Objects.requireNonNull(item, "item"));
        item.collectedBy(this);
    }

    public Inventory getInventory() {
        return inventory;
    }

    public Journal getJournal() {
        return journal;
    }

    /**
     * How hard the player hits: the best weapon carried counts, and with no weapon the player
     * fights bare-handed. The best weapon is found with the {@link Item#BY_WEAPON_DAMAGE}
     * Comparator rather than Item's natural (A-Z) order, because here "biggest" means
     * "hits hardest", not "last alphabetically".
     *
     * @return the damage of the strongest weapon carried, or {@link #UNARMED_DAMAGE}
     */
    @Override
    public int attackDamage() {
        if (inventory.isEmpty()) {
            return UNARMED_DAMAGE;
        }
        Item strongest = Collections.max(inventory.items(), Item.BY_WEAPON_DAMAGE);
        return strongest.weaponDamage() > 0 ? strongest.weaponDamage() : UNARMED_DAMAGE;
    }

    /**
     * An inner class because an inventory always belongs to one player. Items can only be
     * added through Player.take(), so collecting an artifact can't skip the journal.
     */
    public class Inventory {
        private final List<Item> items = new ArrayList<>();

        private void add(Item item) {
            items.add(item);
        }

        public Optional<Item> find(String name) {
            for (Item item : items) {
                if (item.matches(name)) {
                    return Optional.of(item);
                }
            }
            return Optional.empty();
        }

        public boolean remove(Item item) {
            return items.remove(item);
        }

        public List<Item> items() {
            return Collections.unmodifiableList(items);
        }

        /**
         * Lists what the player carries A-Z, using Item's natural order (Comparable). Sorts a
         * copy, so {@link #items()} stays in the order things were picked up.
         *
         * @return a new read-only list of the carried items in name order
         */
        public List<Item> alphabetical() {
            List<Item> sorted = new ArrayList<>(items);
            Collections.sort(sorted);
            return Collections.unmodifiableList(sorted);
        }

        public boolean isEmpty() {
            return items.isEmpty();
        }
    }
}
