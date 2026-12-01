package drownedarchive.item;

import drownedarchive.character.Player;
import drownedarchive.world.NameSet;
import drownedarchive.world.Ruin;

/* A relic of the old city. Picking it up writes its clue into the journal. */
public class Artifact extends Item {
    private final String clue;

    public Artifact(NameSet names, String description, String clue) {
        super(names, description);
        if (clue == null || clue.trim().isEmpty()) {
            throw new IllegalArgumentException("Missing clue for artifact '" + names + "'");
        }
        this.clue = clue;
    }

    @Override
    public void collectedBy(Player player) {
        player.getJournal().record(getName(), clue);
    }

    @Override
    public String use(Player player, Ruin.Chamber here) {
        return "You study the " + getName() + " again. " + clue;
    }
}
