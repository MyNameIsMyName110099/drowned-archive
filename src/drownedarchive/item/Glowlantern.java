package drownedarchive.item;

import java.time.Duration;
import java.util.Objects;
import java.util.Optional;

import drownedarchive.character.Player;
import drownedarchive.world.NameSet;
import drownedarchive.world.Ruin;

/*
 * A lantern with a fixed amount of light, measured in dive time (java.time.Duration), not
 * the real clock. Every swim through a dark ruin burns one swim's worth. It warns at half
 * and at a quarter, and once it goes out the dark starts to hurt.
 */
public class Glowlantern extends Item {
    // The lantern warns when its light falls to these fractions of what it started with.
    private static final int HALF = 2;
    private static final int QUARTER = 4;

    private final Duration startingLight;
    private final Duration perSwim;
    private Duration remaining;

    public Glowlantern(NameSet names, String description, Duration startingLight, Duration perSwim) {
        super(names, description);
        this.startingLight = requirePositive(startingLight, names, "light");
        this.perSwim = requirePositive(perSwim, names, "time per swim");
        this.remaining = startingLight;
    }

    private static Duration requirePositive(Duration value, NameSet names, String what) {
        Objects.requireNonNull(value, what);
        if (value.isZero() || value.isNegative()) {
            throw new IllegalArgumentException("'" + names + "' needs positive " + what + ", got " + value);
        }
        return value;
    }

    /* Burns one swim of light. Returns a warning when the light crosses half, a quarter or runs out. */
    public Optional<String> burnOneSwim() {
        if (!hasLight()) {
            return Optional.empty();
        }
        Duration before = remaining;
        remaining = remaining.compareTo(perSwim) > 0 ? remaining.minus(perSwim) : Duration.ZERO;
        if (!hasLight()) {
            return Optional.of("Your " + getName() + " gutters and goes out. The dark closes in.");
        }
        if (crossed(before, startingLight.dividedBy(QUARTER))) {
            return Optional.of("Your " + getName() + " dims to a flicker: " + format(remaining) + " of light left.");
        }
        if (crossed(before, startingLight.dividedBy(HALF))) {
            return Optional.of("Your " + getName() + " dims: " + format(remaining) + " of light left.");
        }
        return Optional.empty();
    }

    private boolean crossed(Duration before, Duration mark) {
        return before.compareTo(mark) > 0 && remaining.compareTo(mark) <= 0;
    }

    public boolean hasLight() {
        return !remaining.isZero();
    }

    public Duration remaining() {
        return remaining;
    }

    /* "1h 20m": Duration's own toString ("PT1H20M") isn't meant for players. */
    public static String format(Duration time) {
        return time.toHours() + "h " + time.minusHours(time.toHours()).toMinutes() + "m";
    }

    @Override
    public String use(Player player, Ruin.Chamber here) {
        if (!hasLight()) {
            return "Your " + getName() + " is dark. Its light is spent.";
        }
        return "You hold up the " + getName() + ". It has " + format(remaining) + " of light left.";
    }
}
