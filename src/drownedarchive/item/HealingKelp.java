package drownedarchive.item;

import drownedarchive.character.Player;
import drownedarchive.world.NameSet;
import drownedarchive.world.Ruin;

/* Eaten to restore health. It's kept if the player isn't hurt, so it can't be wasted. */
public class HealingKelp extends Item {
    private final int healing;

    public HealingKelp(NameSet names, String description, int healing) {
        super(names, description);
        if (healing <= 0) {
            throw new IllegalArgumentException("'" + names + "' needs positive healing, got " + healing);
        }
        this.healing = healing;
    }

    @Override
    public String use(Player player, Ruin.Chamber here) {
        if (player.getHealth() == player.getMaxHealth()) {
            return "You're not hurt. Better save the " + getName() + " for later.";
        }
        int healed = player.heal(healing);
        player.getInventory().remove(this);
        return "You eat the " + getName() + " and recover " + healed + " health. (Health: "
                + player.getHealth() + "/" + player.getMaxHealth() + ")";
    }
}
