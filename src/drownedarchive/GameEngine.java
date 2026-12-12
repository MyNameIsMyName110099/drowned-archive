package drownedarchive;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import drownedarchive.character.Creature;
import drownedarchive.character.JournalEntry;
import drownedarchive.character.Player;
import drownedarchive.command.Command;
import drownedarchive.command.CommandParser;
import drownedarchive.command.InvalidCommandException;
import drownedarchive.command.Verb;
import drownedarchive.item.Item;
import drownedarchive.item.Key;
import drownedarchive.world.Direction;
import drownedarchive.world.Ruin;

/*
 * Runs the game. handle() takes one line the player typed and returns what the game
 * says back. It never prints anything itself, which means every rule can be tested
 * without a console.
 */
public class GameEngine {
    private static final Logger LOG = LogManager.getLogger(GameEngine.class);

    private static final String PROMPT = "> ";
    private static final String GOODBYE = "You swim back toward the surface. The answers will have to wait.";
    private static final String LOSE_ENDING = "*** GAME OVER ***\n"
            + "Your strength gives out, and the ruins pull you down into the dark. Your people "
            + "will never learn what killed them.";
    // The better ending, for a player who found every artifact on the way down.
    private static final String EVERY_CLUE_EPILOGUE = "Because you found every clue, your journal "
            + "holds the whole story: the oath, the seal, the Vault Guard who gave their lives to "
            + "hold it. The city carves Ysolde's name back onto the walls, with the truth beside it, "
            + "and the Vault Guard are honoured as heroes. Nothing will be forgotten again.";
    static final int CONSOLE_WIDTH = 80;

    private final CommandParser parser = new CommandParser();
    private final Expedition expedition;
    private final Player player;
    private Outcome outcome = Outcome.PLAYING;

    /* A game of just one ruin, which is then also the last. */
    public GameEngine(Ruin ruin) {
        this(() -> Collections.singletonList(ruin));
    }

    /* The world is built here, from the supplier, so a game always starts from fresh ruins. */
    public GameEngine(Supplier<List<Ruin>> world) {
        this.expedition = new Expedition(Objects.requireNonNull(world, "world").get());
        this.player = expedition.getPlayer();
    }

    public String intro() {
        return "THE DROWNED ARCHIVE\n\n"
                + "Your people are dying, and no one can say why. As the city's archaeologist, you "
                + "have come to the ruins of " + expedition.currentRuin().getName() + " to search for answers.\n"
                + "(Type 'help' at any time to see what you can do.)\n\n"
                + describe(player.getLocation());
    }

    public boolean isRunning() {
        return outcome == Outcome.PLAYING;
    }

    public Outcome getOutcome() {
        return outcome;
    }

    /*
     * The main game loop: read a line, handle it, print the reply, repeat until the
     * player quits or the input runs out (Ctrl+Z / Ctrl+D). Read errors are passed up
     * to Main instead of being hidden here.
     */
    public void run(BufferedReader in, PrintStream out) throws IOException {
        out.println(TextWrap.wrap(intro(), CONSOLE_WIDTH));
        while (isRunning()) {
            out.println();
            out.print(PROMPT);
            out.flush();
            String line = in.readLine();
            if (line == null) {
                out.println();
                out.println(quit());
                return;
            }
            out.println(TextWrap.wrap(handle(line), CONSOLE_WIDTH));
        }
    }

    public String handle(String line) {
        if (!isRunning()) {
            throw new IllegalStateException("The game is over (" + outcome + "); no more commands can be handled");
        }
        Command command;
        try {
            command = parser.parse(line);
        } catch (InvalidCommandException e) {
            LOG.info("Invalid command: {}", line);
            return e.getMessage();
        }
        switch (command.getVerb()) {
            case SWIM:    return swim(command.getNoun());
            case LOOK:    return command.hasNoun() ? lookAt(command.getNoun()) : describe(player.getLocation());
            case EXAMINE: return examine(command.getNoun());
            case TAKE:    return take(command.getNoun());
            case USE:     return use(command.getNoun());
            case OPEN:    return open(command.getNoun());
            case ATTACK:  return attack(command.getNoun());
            case INVENTORY: return inventory();
            case JOURNAL: return journal();
            case HELP:    return help();
            case QUIT:    return quit();
            // Only reachable if a new Verb is added without handling it here.
            default:      throw new IllegalStateException("No handler for " + command.getVerb());
        }
    }

    private String swim(String directionWord) {
        Optional<Direction> direction = Direction.fromWord(directionWord);
        if (!direction.isPresent()) {
            return "You can't swim \"" + directionWord + "\". Try north, south, east or west.";
        }
        Optional<Ruin.Chamber> next = player.getLocation().neighbour(direction.get());
        if (!next.isPresent()) {
            return "Solid rock blocks the way " + direction.get() + ".";
        }
        if (player.getLocation().isSealed(direction.get())) {
            return "The way " + direction.get() + " is sealed shut. Maybe something you find could open it.";
        }
        player.moveTo(next.get());
        return describe(next.get());
    }

    // "look north" peeks that way without swimming; "look mural" examines the mural.
    private String lookAt(String thing) {
        Optional<Direction> direction = Direction.fromWord(thing);
        if (!direction.isPresent()) {
            return examine(thing);
        }
        Ruin.Chamber here = player.getLocation();
        String view;
        if (here.isSealed(direction.get())) {
            view = "a sealed door";
        } else {
            view = here.neighbour(direction.get()).map(Ruin.Chamber::getTitle).orElse("solid rock");
        }
        return "To the " + direction.get() + ": " + view + ".";
    }

    /*
     * "open door" is another way to say "use key": it finds a carried key that fits a door
     * here. Only doors open, so "open chest" can't use up a key by accident.
     */
    private String open(String thing) {
        Ruin.Chamber here = player.getLocation();
        if (!here.hasAnySeal()) {
            return "There's nothing here to open.";
        }
        if (!thing.matches(".*\\bdoor\\b.*")) {
            return "You can't open the " + thing + ".";
        }
        for (Item item : player.getInventory().items()) {
            if (item instanceof Key && ((Key) item).fits(here)) {
                return item.use(player, here);
            }
        }
        return "It's sealed tight. You'll need the right key.";
    }

    // Things in the room come before things in your bag, the same order you'd look.
    private String examine(String thing) {
        Ruin.Chamber here = player.getLocation();
        Optional<String> feature = here.feature(thing);
        if (feature.isPresent()) {
            return feature.get();
        }
        Optional<Item> item = here.findItem(thing);
        if (!item.isPresent()) {
            item = player.getInventory().find(thing);
        }
        if (item.isPresent()) {
            return item.get().getDescription();
        }
        Optional<Creature> creature = here.creature();
        if (creature.isPresent() && creature.get().matches(thing)) {
            return creature.get().getDescription();
        }
        return "You don't see any \"" + thing + "\" here.";
    }

    private String take(String thing) {
        Ruin.Chamber here = player.getLocation();
        if (here.feature(thing).isPresent()) {
            return "You can't carry the " + thing + " with you.";
        }
        Optional<Creature> guard = here.creature();
        if (guard.isPresent() && guard.get().matches(thing)) {
            return "You can't carry the " + guard.get().getName() + " with you.";
        }
        if (guard.isPresent() && here.findItem(thing).isPresent()) {
            return "The " + guard.get().getName() + " won't let you near it. You'll have to deal with it first.";
        }
        Optional<Item> item = here.takeItem(thing);
        if (!item.isPresent()) {
            return "There's no \"" + thing + "\" here to take.";
        }
        int cluesBefore = player.getJournal().entries().size();
        player.take(item.get());
        String reply = "You take the " + item.get().getName() + ".";
        if (player.getJournal().entries().size() > cluesBefore) {
            reply += " You copy what it reveals into your journal.";
        }
        return reply;
    }

    private String use(String noun) {
        // "use key on door": the key is what's being used; the door is just where.
        String thing = noun.split("\\s+(on|with|in)(\\s+|$)", 2)[0];
        Optional<Item> item = player.getInventory().find(thing);
        if (!item.isPresent()) {
            return "You aren't carrying any \"" + thing + "\".";
        }
        return item.get().use(player, player.getLocation());
    }

    /**
     * Answers the {@code inventory} command: what the player carries, A-Z (Item's natural
     * order), then their health.
     *
     * @return the text to show the player
     */
    private String inventory() {
        String health = "Health: " + player.getHealth() + "/" + player.getMaxHealth();
        if (player.getInventory().isEmpty()) {
            return "You aren't carrying anything.\n" + health;
        }
        return "You are carrying: " + joinWords(player.getInventory().alphabetical()) + ".\n" + health;
    }

    private String journal() {
        if (player.getJournal().isEmpty()) {
            return "Your journal is empty. Artifacts you find will add clues here.";
        }
        StringBuilder text = new StringBuilder("Your journal:");
        for (JournalEntry entry : player.getJournal().entries()) {
            text.append("\n- ").append(entry.getTitle()).append(": ").append(entry.getClue());
        }
        return text.toString();
    }

    private String help() {
        // Pad every usage to the longest one so the descriptions line up in a column.
        int usageWidth = 0;
        for (Verb verb : Verb.values()) {
            usageWidth = Math.max(usageWidth, verb.getUsage().length());
        }
        StringBuilder text = new StringBuilder("Commands:");
        for (Verb verb : Verb.values()) {
            text.append('\n').append(String.format("  %-" + usageWidth + "s   %s", verb.getUsage(), verb.getHelpText()));
        }
        return text.toString();
    }

    private String quit() {
        outcome = Outcome.QUIT;
        return GOODBYE;
    }

    /*
     * One round of a fight: you hit first, and the creature hits back only if it's still
     * alive. Beating the ruin's guardian wins; running out of health loses.
     */
    private String attack(String target) {
        Ruin.Chamber here = player.getLocation();
        Optional<Creature> found = here.creature();
        if (!found.isPresent() || !found.get().matches(target)) {
            return "There's no \"" + target + "\" here to attack.";
        }
        Creature creature = found.get();
        StringBuilder text = new StringBuilder();
        Optional<String> ward = creature.wardAgainst(player);
        if (ward.isPresent()) {
            text.append(ward.get());
        } else {
            player.attack(creature);
            text.append("You strike the ").append(creature.getName())
                    .append(" for ").append(player.attackDamage()).append('.');
        }
        if (!creature.isAlive()) {
            here.removeCreature();
            text.append('\n').append(creature.defeatText());
            if (creature.isRuinGuardian()) {
                text.append("\n\n").append(finishRuin(creature));
            }
            return text.toString();
        }
        creature.attack(player);
        text.append(" (").append(creature.getName()).append(": ").append(creature.getHealth())
                .append('/').append(creature.getMaxHealth()).append(")\n")
                .append("The ").append(creature.getName()).append(" strikes back for ")
                .append(creature.attackDamage()).append(". (Health: ").append(player.getHealth())
                .append('/').append(player.getMaxHealth()).append(')');
        if (!player.isAlive()) {
            outcome = Outcome.LOST;
            LOG.info("Game lost: killed by {} in {}", creature.getName(), expedition.currentRuin().getName());
            text.append("\n\n").append(LOSE_ENDING);
        }
        return text.toString();
    }

    /*
     * The ruin's boss has fallen: show how the chapter ends, then either win (last ruin) or
     * take the player down into the next ruin.
     */
    private String finishRuin(Creature guardian) {
        Ruin finished = expedition.currentRuin();
        // Expedition refuses a ruin with a boss and no chapter end, so this is always there.
        String chapterEnd = finished.getChapterEnd().get();
        if (expedition.isFinalRuin()) {
            outcome = Outcome.WON;
            LOG.info("Game won: defeated {} in {}", guardian.getName(), finished.getName());
            if (expedition.totalClues() > 0 && player.getJournal().entries().size() >= expedition.totalClues()) {
                return chapterEnd + "\n\n" + EVERY_CLUE_EPILOGUE;
            }
            return chapterEnd;
        }
        expedition.advance();
        Ruin next = expedition.currentRuin();
        LOG.info("Finished {}; moved on to {}", finished.getName(), next.getName());
        StringBuilder text = new StringBuilder(chapterEnd).append("\n\n");
        next.getArrival().ifPresent(arrival -> text.append(arrival).append("\n\n"));
        return text.append(describe(player.getLocation())).toString();
    }

    private String describe(Ruin.Chamber chamber) {
        StringBuilder text = new StringBuilder();
        text.append("== ").append(chamber.getTitle()).append(" ==\n");
        text.append(chamber.getDescription()).append('\n');
        if (!chamber.featureNames().isEmpty()) {
            text.append("You notice: ").append(joinWords(chamber.featureNames())).append(".\n");
        }
        if (!chamber.items().isEmpty()) {
            text.append("You see: ").append(joinWords(chamber.items())).append(".\n");
        }
        if (chamber.creature().isPresent()) {
            text.append("Danger: the ").append(chamber.creature().get().getName()).append(" is here!\n");
        }
        text.append("Exits: ").append(exitList(chamber)).append('.');
        return text.toString();
    }

    private static String exitList(Ruin.Chamber chamber) {
        List<String> exits = new ArrayList<>();
        for (Direction direction : chamber.exits()) {
            exits.add(chamber.isSealed(direction) ? direction + " (sealed)" : direction.toString());
        }
        return joinWords(exits);
    }

    private static String joinWords(List<?> things) {
        if (things.isEmpty()) {
            return "none";
        }
        return things.stream().map(String::valueOf).collect(Collectors.joining(", "));
    }
}
