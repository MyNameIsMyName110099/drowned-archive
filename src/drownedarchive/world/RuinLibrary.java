package drownedarchive.world;

import drownedarchive.character.CorruptedWarrior;
import drownedarchive.character.SeaCreature;
import drownedarchive.item.Artifact;
import drownedarchive.item.HealingKelp;
import drownedarchive.item.Key;
import drownedarchive.item.Weapon;

/*
 * All of the game's map content lives here, so the story text is in one place
 * and the rest of the code never has descriptions mixed into it.
 */
public final class RuinLibrary {

    // Coral Gate balance, against Player.MAX_HEALTH (20) and Player.UNARMED_DAMAGE (1).
    // Clearing the eel with the trident costs 2 health, and the boss costs 15, so the
    // intended route ends on 3 health without the kelp (5 if the eel is skipped).
    // Fighting the warrior bare-handed loses. RuinLibraryTest checks this.
    static final int TRIDENT_DAMAGE = 4;
    static final int KELP_HEALING = 8;
    static final int EEL_HEALTH = 6;
    static final int EEL_DAMAGE = 2;
    static final int WARRIOR_HEALTH = 16;
    static final int WARRIOR_DAMAGE = 5;

    private static final String VAULT_SEAL = "coral-gate-vault";

    private RuinLibrary() {
        // only static builders, no objects
    }

    /*
     * The first ruin. Row 0 is north. Empty cells are solid rock. The Sealed Vault's east
     * door is locked until the shell key is used on it.
     *
     *   Collapsed Archive | Hall of Murals (eel) | Sealed Vault =door= | Inner Vault (boss)
     *   (rock)            | Drowned Courtyard    | Shrine of the Tide  | (rock)
     *   Kelp-Choked Stair | The Coral Gate *     | (rock)              | (rock)
     */
    public static Ruin coralGate() {
        Ruin ruin = new Ruin("The Coral Gate", 3, 4);

        Ruin.Chamber gate = ruin.addChamber(2, 1, "The Coral Gate",
                "A great arch of pink coral marks the entrance to the old city. Half of the arch "
                + "has gone grey and brittle, as if something drained the life out of it.");
        gate.addFeature("arch",
                "Up close, the grey coral is threaded with thin black veins. They pulse faintly "
                + "when you touch them.");
        gate.addFeature("statue",
                "A mermaid guard carved from stone holds a trident across the entrance. Someone "
                + "has scratched a warning into the base: TURN BACK.");

        Ruin.Chamber stair = ruin.addChamber(2, 0, "Kelp-Choked Stair",
                "A spiral stair winds down into darkness, but a wall of kelp has grown over it so "
                + "thick that you can't push through.");
        stair.addFeature("kelp",
                "The kelp is black at the roots and smells of rot. Whatever is wrong with the coral "
                + "is wrong with the kelp too.");

        Ruin.Chamber courtyard = ruin.addChamber(1, 1, "Drowned Courtyard",
                "An open courtyard where merfolk once gathered. A dry fountain stands in the "
                + "middle, and the sand is littered with broken shells.");
        courtyard.addFeature("fountain",
                "The fountain used to pump warm water from a vent below. The vent is choked with "
                + "black sludge.");
        courtyard.addFeature("shells",
                "These shells are cracked from the inside, as if whatever lived in them tried to "
                + "escape.", "shell");
        courtyard.addItem(new Weapon(new NameSet("guard's trident", "trident", "spear"),
                "A city guard's trident, half buried in the sand. The shaft is scratched but the "
                + "three points are still sharp.", TRIDENT_DAMAGE));

        Ruin.Chamber shrine = ruin.addChamber(1, 2, "Shrine of the Tide",
                "A small shrine with a stone altar. Offerings of pearls lie scattered across the "
                + "floor, knocked over in a hurry.");
        shrine.addFeature("altar",
                "Carved into the altar is a prayer to the tide spirits, asking them to keep the "
                + "'sickness from the deep' away from the city.");
        shrine.addFeature("pearls",
                "Cheap offering pearls, most of them cracked. Something small and pale is tucked "
                + "behind the altar.", "pearl");
        shrine.addItem(new Key(new NameSet("shell key", "key"),
                "A key carved from a single pale shell. The pattern on it matches the symbol on "
                + "the vault door.", VAULT_SEAL));
        shrine.addItem(new HealingKelp(new NameSet("healing kelp", "kelp"),
                "A bundle of bright green kelp left as an offering. It's still fresh, untouched "
                + "by the rot. Eating it would close your wounds.", KELP_HEALING));

        Ruin.Chamber hall = ruin.addChamber(0, 1, "Hall of Murals",
                "A long hall lined with murals of the old mermaid kingdom. The paint is faded but "
                + "still readable in the light of your lantern.");
        hall.addFeature("mural",
                "The mural shows mermaid warriors kneeling before a figure wrapped in shadow. The "
                + "figure's face has been scraped away.");
        hall.setCreature(new SeaCreature(new NameSet("corrupted eel", "eel"),
                "A long eel with black veins running under its skin. Its eyes have gone milky "
                + "white, and it snaps at anything that moves.", EEL_HEALTH, EEL_DAMAGE));
        hall.addItem(new Artifact(new NameSet("warrior's sigil", "sigil", "badge"),
                "A silver badge worn by the Vault Guard. The silver has turned black.",
                "The sigil of the Vault Guard, the warriors sworn to protect the city's oldest "
                + "vault. Its silver has turned black, the same black as the veins in the coral."));

        Ruin.Chamber archive = ruin.addChamber(0, 0, "Collapsed Archive",
                "Stone shelves lean against each other where the ceiling caved in. Tablets lie "
                + "everywhere, most of them shattered.");
        archive.addFeature("shelves",
                "The shelves were labelled by year. The newest shelf is empty, as if the record "
                + "keepers left in a hurry.", "shelf");
        archive.addFeature("tablets",
                "Most of the tablets are smashed beyond reading. One of them looks whole.");
        archive.addItem(new Artifact(new NameSet("unbroken tablet", "tablet"),
                "A small stone tablet, cracked at one corner but still readable.",
                "'The warriors went down to the vault to guard it. They did not come back up the "
                + "same.'"));

        Ruin.Chamber vault = ruin.addChamber(0, 2, "Sealed Vault",
                "A round stone door fills the far wall. Something heavy scrapes against it from "
                + "the other side.");
        vault.addFeature("door",
                "The door is sealed with a carved shell symbol. There's a slot in the middle, like "
                + "it's waiting for a key.", "slot");

        Ruin.Chamber innerVault = ruin.addChamber(0, 3, "Inner Vault",
                "A round chamber lit by a sickly green glow. Black veins cover every wall and "
                + "meet in a crack in the floor that leads further down.");
        innerVault.addFeature("crack",
                "The crack is too narrow to swim through. Cold water seeps up from it, and the "
                + "black veins grow thickest around its edges.");
        innerVault.setCreature(new CorruptedWarrior(new NameSet("corrupted warrior", "warrior", "guard"),
                "A mermaid of the Vault Guard, still wearing her armour. Black veins cover her "
                + "scales, and her eyes are empty. She raises her spear when she sees you.",
                WARRIOR_HEALTH, WARRIOR_DAMAGE,
                "The warrior sinks to the floor. The black fades from her eyes, and for a moment "
                + "she knows you. \"It came up... from below the stair,\" she whispers. \"Don't "
                + "let it reach the city.\" Then she is still."));
        vault.sealExit(Direction.EAST, VAULT_SEAL);

        ruin.setChapterEnd("*** CHAPTER ONE COMPLETE ***\n"
                + "The black veins in the coral fade as you swim back through the ruin. The corruption "
                + "came from somewhere deeper, and now you know where to look.\n"
                + "To be continued...");
        ruin.setStart(gate);
        return ruin;
    }
}
