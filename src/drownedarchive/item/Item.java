package drownedarchive.item;

import java.util.Comparator;
import java.util.Objects;

import drownedarchive.character.Player;
import drownedarchive.world.NameSet;
import drownedarchive.world.Ruin;

/**
 * Something the player can pick up and carry. Each kind of item decides for itself what
 * "use" does, so the GameEngine never needs to check which kind it's holding.
 *
 * <p><b>Two ways to order items: Comparable vs Comparator.</b>
 * <ul>
 *   <li><b>Comparable</b> ({@code java.lang.Comparable}) is the order an item has built into
 *       its own class: its <i>natural order</i>. Item implements it with
 *       {@link #compareTo(Item)}, which puts items A-Z by name. A class can only have one
 *       natural order, and anything that sorts "by default" uses it, for example
 *       {@code Collections.sort(list)} or a {@code TreeSet} made with no arguments. The
 *       {@code inventory} command uses this to list what you carry alphabetically.</li>
 *   <li><b>Comparator</b> ({@code java.util.Comparator}) is an order that lives <i>outside</i>
 *       the objects it compares. Its method is {@code compare(a, b)} rather than
 *       {@code a.compareTo(b)}. You can have as many as you like, and Java 8 lets you build
 *       one from a lambda or a method reference ({@code Comparator.comparingInt(...)}, then
 *       {@code reversed()} or {@code thenComparing(...)}). {@link #BY_WEAPON_DAMAGE} orders
 *       items by how hard they hit, which is how {@code Player} picks the best weapon it is
 *       carrying. That order makes no sense as the "natural" one, so it's a Comparator.</li>
 * </ul>
 * Both return a negative number, zero, or a positive number for "comes before", "same
 * place" and "comes after".
 *
 * <p>Item doesn't override {@code equals}, so two different items with the same name are
 * not equal but still compare as 0. The natural order is "not consistent with equals". That's
 * fine for sorting a List (the inventory), but a {@code TreeSet<Item>} would throw one of
 * those items away, so items are never stored in a TreeSet.
 */
public abstract class Item implements Comparable<Item> {

    /**
     * Orders items by the damage they add in a fight, weakest first. Every item that isn't a
     * weapon counts as 0. Use {@code Collections.max(items, BY_WEAPON_DAMAGE)} to find the
     * strongest, or {@code BY_WEAPON_DAMAGE.reversed()} to list the strongest first.
     */
    public static final Comparator<Item> BY_WEAPON_DAMAGE = Comparator.comparingInt(Item::weaponDamage);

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

    /**
     * The natural order: A-Z by name, ignoring upper and lower case. If two names differ
     * only in case, the exact spelling breaks the tie so the order is always the same.
     *
     * @param other the item to compare with
     * @return negative if this item comes first, 0 if the names are the same, positive if it
     *         comes after
     * @throws NullPointerException if {@code other} is null
     */
    @Override
    public final int compareTo(Item other) {
        int ignoringCase = String.CASE_INSENSITIVE_ORDER.compare(getName(), other.getName());
        return ignoringCase != 0 ? ignoringCase : getName().compareTo(other.getName());
    }

    @Override
    public String toString() {
        return getName();
    }
}
