package drownedarchive;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import drownedarchive.character.Player;
import drownedarchive.item.Artifact;
import drownedarchive.item.Item;
import drownedarchive.world.Ruin;

/*
 * One dive through the ruins, from the first to the last: which ruin the player is in,
 * and the player themselves. The ruins are separate maps, so moving between them is a
 * jump to the next ruin's start rather than a swim.
 */
public class Expedition {
    private final List<Ruin> ruins;
    private final Player player;
    // Counted once up front: artifacts leave their chambers when taken, so a live count would shrink.
    private final int totalClues;
    private int current;

    public Expedition(List<Ruin> ruins) {
        List<Ruin> copy = new ArrayList<>(Objects.requireNonNull(ruins, "ruins"));
        if (copy.isEmpty()) {
            throw new IllegalArgumentException("An expedition needs at least one ruin");
        }
        for (Ruin ruin : copy) {
            Objects.requireNonNull(ruin, "ruin");
            if (ruin.hasGuardian() && !ruin.getChapterEnd().isPresent()) {
                throw new IllegalArgumentException(ruin.getName() + " has a boss but no chapter end to show");
            }
        }
        this.ruins = Collections.unmodifiableList(copy);
        this.totalClues = countClues(copy);
        this.player = new Player(copy.get(0).getStart());
    }

    public Player getPlayer() {
        return player;
    }

    public Ruin currentRuin() {
        return ruins.get(current);
    }

    public boolean isFinalRuin() {
        return current == ruins.size() - 1;
    }

    /* Every artifact in every ruin: finding them all earns the better ending. */
    public int totalClues() {
        return totalClues;
    }

    /* Down to the next ruin. The player rests on the way, so they arrive at full health. */
    public void advance() {
        if (isFinalRuin()) {
            throw new IllegalStateException(currentRuin().getName() + " is the last ruin");
        }
        current++;
        player.moveTo(currentRuin().getStart());
        player.heal(player.getMaxHealth());
    }

    private static int countClues(List<Ruin> ruins) {
        int clues = 0;
        for (Ruin ruin : ruins) {
            for (Ruin.Chamber chamber : ruin.allChambers()) {
                for (Item item : chamber.items()) {
                    if (item instanceof Artifact) {
                        clues++;
                    }
                }
            }
        }
        return clues;
    }
}
