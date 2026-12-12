package drownedarchive.character;

import java.util.Optional;

import drownedarchive.world.NameSet;

/*
 * The one behind the corruption, waiting at the bottom of the last ruin. She is a boss like
 * the corrupted warriors, but a ward protects her: blows pass straight through unless the
 * player carries the one thing that can break it. Finding that item is the final puzzle.
 */
public class Mastermind extends CorruptedWarrior {
    private final String wardBreaker;
    private final String wardText;

    public Mastermind(NameSet names, String description, int maxHealth, int damage, String lastWords,
            String wardBreaker, String wardText) {
        super(names, description, maxHealth, damage, lastWords);
        this.wardBreaker = requireText(wardBreaker, "ward breaker for '" + names + "'");
        this.wardText = requireText(wardText, "ward text for '" + names + "'");
    }

    /* The name of the item that breaks her ward. */
    public String getWardBreaker() {
        return wardBreaker;
    }

    @Override
    public Optional<String> wardAgainst(Player attacker) {
        if (attacker.getInventory().find(wardBreaker).isPresent()) {
            return Optional.empty();
        }
        return Optional.of(wardText);
    }
}
