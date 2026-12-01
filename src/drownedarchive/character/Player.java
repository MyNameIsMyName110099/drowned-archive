package drownedarchive.character;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import drownedarchive.item.Item;
import drownedarchive.world.Ruin;

/* The mermaid archaeologist: where they are, how hurt they are, and what they carry. */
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

    /* The best weapon carried counts; with no weapon the player fights bare-handed. */
    @Override
    public int attackDamage() {
        int best = 0;
        for (Item item : inventory.items()) {
            best = Math.max(best, item.weaponDamage());
        }
        return best > 0 ? best : UNARMED_DAMAGE;
    }

    /*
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

        public boolean isEmpty() {
            return items.isEmpty();
        }
    }
}
