package drownedarchive.item;

import java.util.Objects;

import drownedarchive.character.Player;
import drownedarchive.world.NameSet;
import drownedarchive.world.Ruin;

/*
 * Something the player can pick up and carry. Each kind of item decides for itself what
 * "use" does, so the GameEngine never needs to check which kind it's holding.
 */
public abstract class Item {
    private final NameSet names;
    private final String description;

    protected Item(NameSet names, String description) {
        this.names = Objects.requireNonNull(names, "names");
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Missing description for '" + names + "'");
        }
        this.description = description;
    }

    /* What happens when the player uses this item here. Returns what the game says back. */
    public abstract String use(Player player, Ruin.Chamber here);

    /* Called once when the player picks this up. Most items don't need to do anything. */
    public void collectedBy(Player player) {
    }

    /* Damage this item adds in a fight. Only weapons have any. */
    public int weaponDamage() {
        return 0;
    }

    public String getName() {
        return names.getName();
    }

    public NameSet getNames() {
        return names;
    }

    public boolean matches(String word) {
        return names.matches(word);
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return getName();
    }
}
