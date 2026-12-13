package drownedarchive.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import drownedarchive.character.Player;
import drownedarchive.world.NameSet;
import drownedarchive.world.Ruin;

class GlowlanternTest {

    // 2 hours of light, 30 minutes a swim: 4 swims. Half is crossed on swim 2, a quarter on swim 3.
    private final Glowlantern lantern = new Glowlantern(new NameSet("glowlantern", "lantern"),
            "A lantern.", Duration.ofHours(2), Duration.ofMinutes(30));

    @Test
    void startsFull() {
        assertEquals(Duration.ofHours(2), lantern.remaining());
        assertTrue(lantern.hasLight());
    }

    @Test
    void eachSwimBurnsTheSwimTime() {
        lantern.burnOneSwim();
        assertEquals(Duration.ofMinutes(90), lantern.remaining());
    }

    @Test
    void warnsWhenHalfIsReached() {
        assertFalse(lantern.burnOneSwim().isPresent());
        Optional<String> warning = lantern.burnOneSwim();
        assertTrue(warning.isPresent() && warning.get().contains("1h 0m"), warning.toString());
    }

    @Test
    void warnsWhenAQuarterIsReached() {
        lantern.burnOneSwim();
        lantern.burnOneSwim();
        Optional<String> warning = lantern.burnOneSwim();
        assertTrue(warning.isPresent() && warning.get().contains("0h 30m"), warning.toString());
    }

    @Test
    void saysWhenItGoesOut() {
        for (int i = 0; i < 3; i++) {
            lantern.burnOneSwim();
        }
        Optional<String> last = lantern.burnOneSwim();
        assertTrue(last.isPresent() && last.get().contains("goes out"), last.toString());
        assertFalse(lantern.hasLight());
        assertEquals(Duration.ZERO, lantern.remaining());
    }

    @Test
    void neverBurnsBelowZero() {
        for (int i = 0; i < 10; i++) {
            lantern.burnOneSwim();
        }
        assertEquals(Duration.ZERO, lantern.remaining());
    }

    @Test
    void formatsHoursAndMinutes() {
        assertEquals("2h 0m", Glowlantern.format(Duration.ofHours(2)));
        assertEquals("1h 20m", Glowlantern.format(Duration.ofMinutes(80)));
        assertEquals("0h 0m", Glowlantern.format(Duration.ZERO));
    }

    @Test
    void useReportsTheLightLeft() {
        Ruin ruin = new Ruin("Test", 1, 1);
        Player player = new Player(ruin.addChamber(0, 0, "Room", "A room."));
        assertTrue(lantern.use(player, player.getLocation()).contains("2h 0m"));
        for (int i = 0; i < 4; i++) {
            lantern.burnOneSwim();
        }
        assertTrue(lantern.use(player, player.getLocation()).contains("dark"));
    }

    @Test
    void zeroOrNegativeTimesRejected() {
        NameSet names = new NameSet("lantern");
        assertThrows(IllegalArgumentException.class,
                () -> new Glowlantern(names, "A lantern.", Duration.ZERO, Duration.ofMinutes(10)));
        assertThrows(IllegalArgumentException.class,
                () -> new Glowlantern(names, "A lantern.", Duration.ofHours(1), Duration.ofMinutes(-5)));
        assertThrows(NullPointerException.class, () -> new Glowlantern(names, "A lantern.", null, Duration.ofMinutes(10)));
    }
}
