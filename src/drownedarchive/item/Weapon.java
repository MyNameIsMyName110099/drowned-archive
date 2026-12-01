package drownedarchive.item;

import drownedarchive.character.Player;
import drownedarchive.world.NameSet;
import drownedarchive.world.Ruin;

/* Carrying a weapon is enough: the player always fights with the best one they have. */
public class Weapon extends Item {
    private final int damage;

    public Weapon(NameSet names, String description, int damage) {
        super(names, description);
        if (damage <= 0) {
            throw new IllegalArgumentException("Weapon '" + names + "' needs positive damage, got " + damage);
        }
        this.damage = damage;
    }

    @Override
    public int weaponDamage() {
        return damage;
    }

    @Override
    public String use(Player player, Ruin.Chamber here) {
        return "You grip the " + getName() + ", ready to fight. (Try 'attack <creature>'.)";
    }
}
