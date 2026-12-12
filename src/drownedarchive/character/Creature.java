package drownedarchive.character;

import java.util.Objects;
import java.util.Optional;

import drownedarchive.world.NameSet;

/*
 * Something hostile living in the ruins. Every hit it lands does the same damage, so
 * fights are a puzzle (find a weapon, carry healing) rather than luck.
 */
public abstract class Creature extends Combatant {
    private final NameSet names;
    private final String description;
    private final int damage;

    protected Creature(NameSet names, String description, int maxHealth, int damage) {
        super(Objects.requireNonNull(names, "names").getName(), maxHealth);
        if (damage <= 0) {
            throw new IllegalArgumentException(names + " needs positive damage, got " + damage);
        }
        this.names = names;
        this.description = requireText(description, "description for '" + names + "'");
        this.damage = damage;
    }

    /* True for the boss at the end of a ruin. Defeating it finishes the ruin. */
    public abstract boolean isRuinGuardian();

    /* What the game says when this creature is beaten. */
    public abstract String defeatText();

    /*
     * If something protects this creature from the attacker's blows, says what the player sees
     * instead of a hit. Ordinary creatures have no protection.
     */
    public Optional<String> wardAgainst(Player attacker) {
        return Optional.empty();
    }

    @Override
    public int attackDamage() {
        return damage;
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

    static String requireText(String text, String what) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Missing " + what);
        }
        return text;
    }
}
