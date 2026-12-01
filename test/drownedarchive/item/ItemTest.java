package drownedarchive.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import drownedarchive.character.Player;
import drownedarchive.world.Direction;
import drownedarchive.world.NameSet;
import drownedarchive.world.Ruin;

class ItemTest {

    // [vault] [inner]  - the way east is sealed with "shell"
    private final Ruin ruin = new Ruin("Test Ruin", 1, 2);
    private final Ruin.Chamber vault = ruin.addChamber(0, 0, "Vault", "A vault.");
    private final Ruin.Chamber inner = ruin.addChamber(0, 1, "Inner", "Inside.");
    private final Player player = new Player(vault);

    @Test
    void collectingAnArtifactRecordsItsClue() {
        player.take(new Artifact(new NameSet("tablet"), "A stone tablet.", "They did not come back."));
        assertEquals("They did not come back.", player.getJournal().entries().get(0).getClue());
    }

    @Test
    void usingAnArtifactRereadsTheClue() {
        Artifact tablet = new Artifact(new NameSet("tablet"), "A stone tablet.", "They did not come back.");
        player.take(tablet);
        assertTrue(tablet.use(player, vault).contains("They did not come back."));
    }

    @Test
    void kelpHealsAndIsUsedUp() {
        HealingKelp kelp = new HealingKelp(new NameSet("healing kelp"), "Green kelp.", 8);
        player.take(kelp);
        player.takeDamage(10);
        kelp.use(player, vault);
        assertEquals(Player.MAX_HEALTH - 2, player.getHealth());
        assertFalse(player.getInventory().find("healing kelp").isPresent());
    }

    @Test
    void kelpAtFullHealthIsKept() {
        HealingKelp kelp = new HealingKelp(new NameSet("healing kelp"), "Green kelp.", 8);
        player.take(kelp);
        String reply = kelp.use(player, vault);
        assertTrue(reply.contains("not hurt"));
        assertTrue(player.getInventory().find("healing kelp").isPresent());
    }

    @Test
    void keyOpensMatchingSealAndIsUsedUp() {
        vault.sealExit(Direction.EAST, "shell");
        Key key = new Key(new NameSet("shell key"), "A key.", "shell");
        player.take(key);
        String reply = key.use(player, vault);
        assertFalse(vault.isSealed(Direction.EAST));
        assertTrue(reply.contains("east"));
        assertFalse(player.getInventory().find("shell key").isPresent());
    }

    @Test
    void keyWithNothingToOpenIsKept() {
        Key key = new Key(new NameSet("shell key"), "A key.", "shell");
        player.take(key);
        key.use(player, inner);
        assertTrue(player.getInventory().find("shell key").isPresent());
    }

    @Test
    void keyDoesNotOpenADifferentSeal() {
        vault.sealExit(Direction.EAST, "pearl");
        Key key = new Key(new NameSet("shell key"), "A key.", "shell");
        player.take(key);
        key.use(player, vault);
        assertTrue(vault.isSealed(Direction.EAST));
    }

    @Test
    void onlyWeaponsAddDamage() {
        assertEquals(4, new Weapon(new NameSet("trident"), "A trident.", 4).weaponDamage());
        assertEquals(0, new Key(new NameSet("key"), "A key.", "shell").weaponDamage());
    }

    @Test
    void weaponDamageMustBePositive() {
        assertThrows(IllegalArgumentException.class, () -> new Weapon(new NameSet("stick"), "A stick.", 0));
    }

    @Test
    void healingAmountMustBePositive() {
        assertThrows(IllegalArgumentException.class, () -> new HealingKelp(new NameSet("kelp"), "Kelp.", 0));
    }

    @Test
    void itemsNeedADescription() {
        assertThrows(IllegalArgumentException.class, () -> new Weapon(new NameSet("trident"), " ", 4));
    }
}
