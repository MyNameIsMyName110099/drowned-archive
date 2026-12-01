package drownedarchive.character;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CombatantTest {

    // The smallest possible fighter, so these tests only cover what Combatant itself does.
    private static class Dummy extends Combatant {
        Dummy(int maxHealth) {
            super("dummy", maxHealth);
        }

        @Override
        public int attackDamage() {
            return 3;
        }
    }

    private final Dummy dummy = new Dummy(10);

    @Test
    void startsAtFullHealth() {
        assertEquals(10, dummy.getHealth());
        assertEquals(10, dummy.getMaxHealth());
        assertTrue(dummy.isAlive());
    }

    @Test
    void damageLowersHealth() {
        dummy.takeDamage(4);
        assertEquals(6, dummy.getHealth());
    }

    @Test
    void healthNeverDropsBelowZero() {
        dummy.takeDamage(25);
        assertEquals(0, dummy.getHealth());
    }

    @Test
    void notAliveAtZeroHealth() {
        dummy.takeDamage(10);
        assertFalse(dummy.isAlive());
    }

    @Test
    void healingStopsAtMaxAndReturnsAmountHealed() {
        dummy.takeDamage(3);
        assertEquals(3, dummy.heal(8));
        assertEquals(10, dummy.getHealth());
    }

    @Test
    void attackDealsAttackDamageToTarget() {
        Dummy target = new Dummy(10);
        dummy.attack(target);
        assertEquals(7, target.getHealth());
    }

    @Test
    void rejectsNegativeDamageOrHealing() {
        assertThrows(IllegalArgumentException.class, () -> dummy.takeDamage(-1));
        assertThrows(IllegalArgumentException.class, () -> dummy.heal(-1));
    }

    @Test
    void rejectsZeroMaxHealth() {
        assertThrows(IllegalArgumentException.class, () -> new Dummy(0));
    }
}
