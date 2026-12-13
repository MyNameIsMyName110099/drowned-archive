package drownedarchive.world;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;

import drownedarchive.character.CorruptedWarrior;
import drownedarchive.character.Mastermind;
import drownedarchive.character.SeaCreature;
import drownedarchive.item.Artifact;
import drownedarchive.item.Glowlantern;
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

    // Sunken Library balance. The player arrives at full health (20) with the trident, and
    // usually the Coral Gate's kelp. The blade kills the anglerfish in two hits (taking 3)
    // and the captain in four (taking 15). There's no way back up, so that must be survivable
    // even on 17 health with every heal already eaten. With the trident and no healing, the
    // captain lands 5 hits (25) and wins. CampaignTest checks this.
    static final int BLADE_DAMAGE = 6;
    static final int GRAPES_HEALING = 8;
    static final int ANGLERFISH_HEALTH = 12;
    static final int ANGLERFISH_DAMAGE = 3;
    static final int CAPTAIN_HEALTH = 24;
    static final int CAPTAIN_DAMAGE = 5;

    // Drowned Archive balance. The player arrives at full health (20) with the blade, usually
    // with no healing left. The hammerhead costs 4. Ysolde takes five blade hits and lands
    // four (16): after fighting the hammerhead that needs the silverweed, and eating it early
    // (back up to 20) is still enough. Without the broken seal her ward makes every blow miss.
    // CampaignTest checks this.
    static final int HAMMERHEAD_HEALTH = 12;
    static final int HAMMERHEAD_DAMAGE = 4;
    static final int SILVERWEED_HEALING = 8;
    static final int YSOLDE_HEALTH = 30;
    static final int YSOLDE_DAMAGE = 4;

    // The archive is dark. The glowlantern holds 3h of light and each swim takes 10 minutes:
    // 18 swims. The intended route needs 5 and exploring every chamber about 10, so it only runs
    // out for a player who is lost. After that every swim costs 2 health.
    // CampaignTest checks the intended route never sees a warning.
    static final Duration LANTERN_LIGHT = Duration.ofHours(3);
    static final Duration LANTERN_PER_SWIM = Duration.ofMinutes(10);
    static final int DARKNESS_DAMAGE = 2;

    private static final String VAULT_SEAL = "coral-gate-vault";
    private static final String BRONZE_SEAL = "library-bronze-door";
    // The artifact whose name breaks Ysolde's ward; used for both, so they can't drift apart.
    private static final String WARD_BREAKER = "broken seal";

    private RuinLibrary() {
        // only static builders, no objects
    }

    /* Every ruin, in the order the player dives through them. Built fresh on each call. */
    public static List<Ruin> campaign() {
        return Arrays.asList(coralGate(), sunkenLibrary(), drownedArchive());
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
                + "The black veins in the coral fade as you swim back through the ruin. When you reach "
                + "the Kelp-Choked Stair, the rotten kelp has crumbled to ash, as if whatever fed it "
                + "died with the warrior. The corruption came from somewhere deeper, and now the way "
                + "down is open.");
        ruin.setStart(gate);
        return ruin;
    }

    /*
     * The second ruin, below the Kelp-Choked Stair: the city's great library. The Captain's
     * Watch can only be reached through the bronze door.
     *
     *   Reading Room       | (rock)              | Captain's Watch (boss)
     *   Copyists' Hall     | Flooded Atrium (fish)| Bronze Door  (door north)
     *   Great Stacks       | Foot of the Stair * | Collapsed Study
     */
    public static Ruin sunkenLibrary() {
        Ruin ruin = new Ruin("The Sunken Library", 3, 3);
        ruin.setArrival("You swim down the spiral stair, past the ash of the dead kelp, deeper than "
                + "anyone from the city has gone in a hundred years. The water turns cold and still. At "
                + "the bottom, rows of stone shelves stretch away into the dark: the Sunken Library, "
                + "where your people once kept every record they had.");

        Ruin.Chamber foot = ruin.addChamber(2, 1, "Foot of the Stair",
                "The stair ends in a wide landing. Carved letters over the arch read HALL OF RECORDS, "
                + "but someone has hacked away the line beneath them.");
        foot.addFeature("arch",
                "Under the chisel marks you can just make out three words: '...THE FIRST ARCHIVIST'. "
                + "Whoever scraped this away didn't want her remembered.", "letters", "words");
        foot.addFeature("stair",
                "The stair you came down. Far above, a little light still reaches the Coral Gate.");

        Ruin.Chamber stacks = ruin.addChamber(2, 0, "Great Stacks",
                "Shelves taller than any building in the city, packed with scroll cases. Most of the "
                + "cases are swollen shut. A guard's belt hangs from a hook by the door.");
        stacks.addFeature("shelves",
                "The labels go back a thousand years. One whole shelf, marked DEEP ARCHIVE, is empty, "
                + "and the dust around it has been disturbed recently.", "shelf", "scrolls");
        stacks.addFeature("belt",
                "A Vault Guard's belt. The pouch is open, as if the guard left in a hurry.", "hook");
        stacks.addItem(new Key(new NameSet("bronze key", "key"),
                "A heavy bronze key stamped with an open book, the sign of the archivists.", BRONZE_SEAL));

        Ruin.Chamber copyists = ruin.addChamber(1, 0, "Copyists' Hall",
                "Long stone desks where scribes once copied old records onto fresh tablets. A rack "
                + "of weapons stands by the wall, all but one of them rusted away.");
        copyists.addFeature("desks",
                "Every desk is covered in the same sentence, copied over and over in a shaky hand: "
                + "'She is still listening.'", "desk", "sentence");
        copyists.addFeature("rack",
                "The guards' weapon rack. Most of the blades have rotted, but a red coral one still "
                + "gleams.", "weapons");
        copyists.addItem(new Weapon(new NameSet("coral blade", "blade", "sword"),
                "A short sword grown from red coral, harder than stone and lighter than bone.",
                BLADE_DAMAGE));

        Ruin.Chamber reading = ruin.addChamber(0, 0, "Reading Room",
                "A quiet round room with a domed ceiling. A ledger lies open on the reading stand, as "
                + "if someone was interrupted halfway through a line.");
        reading.addFeature("stand",
                "A stone reading stand. Its lamp has gone out, but the oil in it is fresh.",
                "lamp", "reading stand");
        reading.addFeature("dome",
                "Painted stars cover the dome. In the middle, where the brightest star should be, "
                + "there is only a black stain.", "ceiling", "stars");
        reading.addItem(new Artifact(new NameSet("archivist's ledger", "ledger"),
                "The keeper's ledger, its last page still damp.",
                "'By order of the First Archivist, Ysolde: the Deep Archive is sealed forever. Her "
                + "name is to be scraped from every wall. None may go down.'"));

        Ruin.Chamber atrium = ruin.addChamber(1, 1, "Flooded Atrium",
                "The library's great hall. A statue stands in the middle, surrounded by drifting "
                + "pages, and something with a glowing lure moves between the columns.");
        atrium.addFeature("statue",
                "A robed mermaid holding an open book. Like the figure in the Coral Gate's mural, "
                + "her face has been chiselled away.");
        atrium.addFeature("columns",
                "Black veins climb the columns, thickest on the side that faces the deep.", "column");
        atrium.setCreature(new SeaCreature(new NameSet("corrupted anglerfish", "anglerfish", "fish"),
                "A huge anglerfish with veins of black under its skin. Its lure gives off a sick green "
                + "glow, and its teeth are as long as your fingers.", ANGLERFISH_HEALTH, ANGLERFISH_DAMAGE));
        atrium.addItem(new Artifact(new NameSet("torn page", "page"),
                "A page torn from a much older book, caught in the anglerfish's jaws.",
                "'Ysolde would not die. She sealed herself below with the oldest records, and the "
                + "Vault Guard swore to keep her there. But she is patient, and she is hungry.'"));

        Ruin.Chamber study = ruin.addChamber(2, 2, "Collapsed Study",
                "A private study, half buried where the ceiling came down. A bowl on the desk is "
                + "overgrown with bright sea grapes.");
        study.addFeature("bowl",
                "Someone kept sea grapes growing here. The rot hasn't reached them yet.");
        study.addFeature("rubble",
                "Under the rubble you can see the corner of a desk and a broken chair.", "ceiling");
        study.addItem(new HealingKelp(new NameSet("sea grapes", "grapes"),
                "A cluster of glowing green sea grapes. Eating them would close your wounds.",
                GRAPES_HEALING));

        Ruin.Chamber bronzeDoor = ruin.addChamber(1, 2, "Bronze Door",
                "A narrow hall that ends at a great bronze door. Scratches cover the metal, all on "
                + "this side.");
        bronzeDoor.addFeature("door",
                "The door is stamped with an open book. There's a keyhole under it.", "keyhole");
        bronzeDoor.addFeature("scratches",
                "Claw marks, made by something trying to get IN.", "scratch");

        Ruin.Chamber watch = ruin.addChamber(0, 2, "Captain's Watch",
                "The guard post at the bottom of the library. Behind the post, a shaft drops straight "
                + "down into blackness, and a cold current pulls toward it.");
        watch.addFeature("shaft",
                "The shaft goes down further than you can see. Black veins line it like roots.");
        watch.setCreature(new CorruptedWarrior(new NameSet("Captain of the Vault Guard", "captain"),
                "The Captain of the Vault Guard, in armour gone green with age. The corruption has "
                + "turned her eyes black. She stands between you and the shaft.",
                CAPTAIN_HEALTH, CAPTAIN_DAMAGE,
                "The captain drops her spear. \"We were meant to keep Ysolde sealed,\" she gasps. "
                + "\"But she whispered to us through the stone... and one by one we listened. She "
                + "feeds on our people to stay alive. Find what's left of her seal.\""));
        bronzeDoor.sealExit(Direction.NORTH, BRONZE_SEAL);

        ruin.setChapterEnd("*** CHAPTER TWO COMPLETE ***\n"
                + "The library goes quiet. You know her name now: Ysolde, the First Archivist, who "
                + "would rather drain her own people than die. The shaft behind the Captain's Watch "
                + "leads down to the place she was sealed.");
        ruin.setStart(foot);
        return ruin;
    }

    /*
     * The last ruin, at the bottom of the shaft: the Deep Archive where Ysolde sealed herself.
     * Her ward only breaks for someone carrying what's left of the seal that held her.
     *
     *   Ysolde's Sanctum (boss) | Hall of Names              | (rock)
     *   (rock)                  | Black Spring (hammerhead)  | Tomb of the Keepers
     *   Silent Gallery          | Archive Gate *             | Sealing Chamber
     */
    public static Ruin drownedArchive() {
        Ruin ruin = new Ruin("The Drowned Archive", 3, 3);
        ruin.setArrival("You let the current pull you down the shaft. It goes on far longer than "
                + "it should, until the walls fall away and you drift into a vast, silent hall. No "
                + "fish, no kelp. Your lantern gutters and dies in the cold, dead water. This is the "
                + "Drowned Archive, the deepest place your people ever built, and it is pitch dark.");
        ruin.setDarkness(DARKNESS_DAMAGE);

        Ruin.Chamber gate = ruin.addChamber(2, 1, "Archive Gate",
                "Two stone doors lie flat on the floor, blown outward from inside. Beyond them, black "
                + "veins run along every wall, all flowing the same way: north, toward the heart of "
                + "the archive.");
        gate.addFeature("doors",
                "The doors were sealed with a great carved seal. The seal is gone, cracked out of the "
                + "stone, and the pieces were carried away.", "door", "seal marks");
        gate.addFeature("veins",
                "The veins are warm. Something at the end of them is alive.", "vein");
        gate.addItem(new Glowlantern(new NameSet("glowlantern", "lantern", "glow lantern", "torch"),
                "An archivist's lantern of glowing coral, still faintly lit. It burns slowly, but it "
                + "won't burn forever. Every swim through the dark uses some of its light.",
                LANTERN_LIGHT, LANTERN_PER_SWIM));

        Ruin.Chamber gallery = ruin.addChamber(2, 0, "Silent Gallery",
                "A long gallery of portraits carved in stone: every First Archivist, side by side. "
                + "The last carving has been smashed so hard the wall is cracked.");
        gallery.addFeature("portraits",
                "Archivist after archivist, each one older than the last. Under every carving is the "
                + "same oath: 'I will keep the records, and then I will let go.'", "carvings", "oath");
        gallery.addFeature("crack",
                "Behind the smashed carving, someone wrote in the stone with a claw: 'I will not let "
                + "go.'", "wall");

        Ruin.Chamber sealing = ruin.addChamber(2, 2, "Sealing Chamber",
                "A round chamber with a pedestal in the middle. Whatever stood on it was smashed, and "
                + "a pale half-disc of shell lies among the pieces.");
        sealing.addFeature("pedestal",
                "Words around the rim of the pedestal: 'What held her once can hold her again.'",
                "rim", "words");
        sealing.addItem(new Artifact(new NameSet(WARD_BREAKER, "seal", "half-disc"),
                "Half of a great seal of white shell. It's cold to the touch, and the black veins "
                + "shrink away from it.",
                "The Vault Guard didn't just guard Ysolde: they held her seal shut. Carry what's left "
                + "of it and her ward will break against it."));

        Ruin.Chamber tomb = ruin.addChamber(1, 2, "Tomb of the Keepers",
                "Stone coffins line the walls, the resting places of the archivists. Silver weed grows "
                + "over them, the only living thing you've seen down here.");
        tomb.addFeature("coffins",
                "Every coffin has been opened from the outside and is empty. The bodies were taken "
                + "somewhere north.", "coffin");
        tomb.addItem(new HealingKelp(new NameSet("silverweed", "weed"),
                "A handful of silver weed that glows faintly. It grows where the corruption can't.",
                SILVERWEED_HEALING));

        Ruin.Chamber spring = ruin.addChamber(1, 1, "Black Spring",
                "Thick black water bubbles up from a crack in the floor and runs into the veins. A "
                + "hammerhead circles the spring, and a stone frame rests at the bottom.");
        spring.addFeature("spring",
                "This is where the corruption pours out into the sea. It rises from below, but "
                + "something above it is drinking it in.", "water");
        spring.setCreature(new SeaCreature(new NameSet("corrupted hammerhead", "hammerhead", "shark"),
                "A hammerhead shark, its skin cracked and leaking black. It swims a tight circle "
                + "around the spring as if guarding it.", HAMMERHEAD_HEALTH, HAMMERHEAD_DAMAGE));
        spring.addItem(new Artifact(new NameSet("faded portrait", "portrait", "frame"),
                "The last First Archivist's portrait, the one that was torn from the gallery wall. "
                + "Her face is still there.",
                "Ysolde's face: the same face scraped off every mural and statue in the city. Her "
                + "people tried to forget her, so that no one would ever go looking for her."));

        Ruin.Chamber names = ruin.addChamber(0, 1, "Hall of Names",
                "Thousands of names are carved into the walls, every mermaid ever recorded. Fresh "
                + "lines glow faintly green, more of them each moment.");
        names.addFeature("names",
                "The glowing names are the newest: your people, the ones who died this year. Next "
                + "to each one, a line of black vein runs west.", "walls", "lines");

        Ruin.Chamber sanctum = ruin.addChamber(0, 0, "Ysolde's Sanctum",
                "Every black vein in the archive ends here, in a throne of fused coral and bone. On "
                + "it sits a mermaid so old she is almost transparent.");
        sanctum.addFeature("throne",
                "The throne is built from the bones of the keepers taken from their tombs.",
                "bones");
        sanctum.setCreature(new Mastermind(new NameSet("First Archivist", "ysolde", "archivist"),
                "Ysolde, the First Archivist. Black veins run from the walls into her skin. She "
                + "smiles when she sees you. \"Another archivist,\" she says. \"You came all this way "
                + "to remember me.\"",
                YSOLDE_HEALTH, YSOLDE_DAMAGE,
                "Ysolde's light flickers out. \"I only wanted... to be remembered,\" she whispers, and "
                + "the throne crumbles under her.",
                WARD_BREAKER,
                "Your blow passes through Ysolde like smoke. \"Nothing you carry can touch me,\" she "
                + "laughs."));

        ruin.setChapterEnd("*** THE END ***\n"
                + "One by one the black veins go dark. Far above, the coral of the Coral Gate turns "
                + "pink again, and the kelp on the stair grows back green. You swim home with the "
                + "truth: your people weren't dying of a sickness. They were being eaten by their "
                + "own history. This time, you'll make sure it's written down.");
        ruin.setEveryClueEnding("Because you found every clue, your journal holds the whole story: "
                + "the oath, the seal, the Vault Guard who gave their lives to hold it. The city "
                + "carves Ysolde's name back onto the walls, with the truth beside it, and the Vault "
                + "Guard are honoured as heroes. Nothing will be forgotten again.");
        ruin.setStart(gate);
        return ruin;
    }
}
