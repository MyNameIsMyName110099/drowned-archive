package drownedarchive.character;

import drownedarchive.world.NameSet;

/* An ordinary corrupted animal, like an eel. It guards a chamber, not the whole ruin. */
public class SeaCreature extends Creature {

    public SeaCreature(NameSet names, String description, int maxHealth, int damage) {
        super(names, description, maxHealth, damage);
    }

    @Override
    public boolean isRuinGuardian() {
        return false;
    }

    @Override
    public String defeatText() {
        return "The " + getName() + " goes still and sinks into the dark.";
    }
}
