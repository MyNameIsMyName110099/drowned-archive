package drownedarchive.item;

import java.util.Optional;

import drownedarchive.character.Player;
import drownedarchive.world.Direction;
import drownedarchive.world.NameSet;
import drownedarchive.world.Ruin;

/* Opens the one seal that matches its seal id. The key stays in the lock once it's used. */
public class Key extends Item {
    private final String sealId;

    public Key(NameSet names, String description, String sealId) {
        super(names, description);
        if (sealId == null || sealId.trim().isEmpty()) {
            throw new IllegalArgumentException("Missing seal id for key '" + names + "'");
        }
        this.sealId = sealId;
    }

    /* True if this chamber has the door this key opens. */
    public boolean fits(Ruin.Chamber here) {
        return here.hasSeal(sealId);
    }

    @Override
    public String use(Player player, Ruin.Chamber here) {
        Optional<Direction> opened = here.unseal(sealId);
        if (!opened.isPresent()) {
            return "There's nothing here the " + getName() + " fits.";
        }
        player.getInventory().remove(this);
        return "The " + getName() + " slides into the seal and turns. With a deep grinding sound, "
                + "the way " + opened.get() + " opens.";
    }
}
