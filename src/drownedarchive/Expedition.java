package drownedarchive;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import drownedarchive.character.Creature;
import drownedarchive.character.Mastermind;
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
    // Every command that changed or read the game, in order: replaying them rebuilds it.
    private final List<String> history = new ArrayList<>();
    private int current;

    public Expedition(List<Ruin> ruins) {
        List<Ruin> copy = new ArrayList<>(Objects.requireNonNull(ruins, "ruins"));
        if (copy.isEmpty()) {
            throw new IllegalArgumentException("An expedition needs at least one ruin");
        }
        requirePlayable(copy);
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

    public void record(String command) {
        history.add(Objects.requireNonNull(command, "command"));
    }

    public List<String> history() {
        return Collections.unmodifiableList(history);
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

    /*
     * The ruins are typed by hand, so check here that the run can actually be finished. A
     * mistake then shows when the game starts instead of after an hour of play: a ruin you
     * can't leave because it has no boss, or a mastermind whose ward nothing can break.
     */
    private static void requirePlayable(List<Ruin> ruins) {
        Set<Ruin> seen = Collections.newSetFromMap(new IdentityHashMap<Ruin, Boolean>());
        for (int i = 0; i < ruins.size(); i++) {
            Ruin ruin = Objects.requireNonNull(ruins.get(i), "ruin");
            if (!seen.add(ruin)) {
                throw new IllegalArgumentException(ruin.getName() + " is in the expedition twice");
            }
            ruin.getStart();
            List<Creature> guardians = ruin.guardians();
            if (guardians.size() > 1) {
                throw new IllegalArgumentException(ruin.getName() + " has more than one boss");
            }
            // A lone ruin may have no boss (a place to wander); in a longer run every ruin needs
            // one, as a boss's fall is the only way out of a ruin and the only way to win.
            if (ruins.size() > 1 && guardians.isEmpty()) {
                throw new IllegalArgumentException(ruin.getName() + " has no boss, so it could never be finished");
            }
            if (!guardians.isEmpty() && !ruin.getChapterEnd().isPresent()) {
                throw new IllegalArgumentException(ruin.getName() + " has a boss but no chapter end to show");
            }
            for (Creature guardian : guardians) {
                if (guardian instanceof Mastermind) {
                    requireItemExists(ruins, ((Mastermind) guardian).getWardBreaker());
                }
            }
        }
    }

    private static void requireItemExists(List<Ruin> ruins, String itemName) {
        for (Ruin ruin : ruins) {
            for (Ruin.Chamber chamber : ruin.allChambers()) {
                if (chamber.findItem(itemName).isPresent()) {
                    return;
                }
            }
        }
        throw new IllegalArgumentException("Nothing called '" + itemName + "' exists to break the ward");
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
