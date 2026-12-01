package drownedarchive.character;

import drownedarchive.world.NameSet;

/*
 * A mermaid warrior twisted by the corruption: the boss at the end of a ruin.
 * Her last words are part of the story, so each warrior is given her own.
 */
public class CorruptedWarrior extends Creature {
    private final String lastWords;

    public CorruptedWarrior(NameSet names, String description, int maxHealth, int damage, String lastWords) {
        super(names, description, maxHealth, damage);
        this.lastWords = requireText(lastWords, "last words for '" + names + "'");
    }

    @Override
    public boolean isRuinGuardian() {
        return true;
    }

    @Override
    public String defeatText() {
        return lastWords;
    }
}
