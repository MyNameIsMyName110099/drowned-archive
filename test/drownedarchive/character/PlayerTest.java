package drownedarchive.character;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;

import org.junit.jupiter.api.Test;

import drownedarchive.item.Artifact;
import drownedarchive.item.Item;
import drownedarchive.item.Key;
import drownedarchive.item.Weapon;
import drownedarchive.world.NameSet;
import drownedarchive.world.Ruin;

class PlayerTest {

    private final Ruin ruin = new Ruin("Test Ruin", 1, 2);
    private final Ruin.Chamber left = ruin.addChamber(0, 0, "Left", "Left room.");
    private final Ruin.Chamber right = ruin.addChamber(0, 1, "Right", "Right room.");

    @Test
    void startsWhereItIsPlaced() {
        assertSame(left, new Player(left).getLocation());
    }

    @Test
    void moveToChangesLocation() {
        Player player = new Player(left);
        player.moveTo(right);
        assertSame(right, player.getLocation());
    }

    @Test
    void cannotBeNowhere() {
        assertThrows(NullPointerException.class, () -> new Player(null));
        assertThrows(NullPointerException.class, () -> new Player(left).moveTo(null));
    }

    @Test
    void startsAtFullHealthWithNothing() {
        Player player = new Player(left);
        assertEquals(Player.MAX_HEALTH, player.getHealth());
        assertTrue(player.getInventory().isEmpty());
        assertTrue(player.getJournal().isEmpty());
    }

    @Test
    void fightsUnarmedWithoutAWeapon() {
        assertEquals(Player.UNARMED_DAMAGE, new Player(left).attackDamage());
    }

    @Test
    void fightsWithTheBestWeaponCarried() {
        Player player = new Player(left);
        player.take(new Weapon(new NameSet("dagger"), "A dagger.", 2));
        player.take(new Weapon(new NameSet("trident"), "A trident.", 4));
        assertEquals(4, player.attackDamage());
    }

    // The axe hits hardest but the trident is last A-Z, so only a damage order picks the axe.
    @Test
    void picksStrongestWeaponByDamageNotByName() {
        Player player = new Player(left);
        player.take(new Weapon(new NameSet("axe"), "An axe.", 5));
        player.take(new Weapon(new NameSet("trident"), "A trident.", 4));
        assertEquals(5, player.attackDamage());
    }

    @Test
    void fightsUnarmedCarryingOnlyNonWeapons() {
        Player player = new Player(left);
        player.take(new Key(new NameSet("shell key"), "A key.", "shell"));
        assertEquals(Player.UNARMED_DAMAGE, player.attackDamage());
    }

    @Test
    void alphabeticalListsItemsAToZ() {
        Player player = new Player(left);
        Item trident = new Weapon(new NameSet("trident"), "A trident.", 4);
        Item key = new Key(new NameSet("shell key"), "A key.", "shell");
        player.take(trident);
        player.take(key);
        assertEquals(Arrays.asList(key, trident), player.getInventory().alphabetical());
    }

    @Test
    void alphabeticalOfEmptyInventoryIsEmpty() {
        assertTrue(new Player(left).getInventory().alphabetical().isEmpty());
    }

    @Test
    void alphabeticalDoesNotChangePickupOrder() {
        Player player = new Player(left);
        Item trident = new Weapon(new NameSet("trident"), "A trident.", 4);
        Item key = new Key(new NameSet("shell key"), "A key.", "shell");
        player.take(trident);
        player.take(key);
        player.getInventory().alphabetical();
        assertEquals(Arrays.asList(trident, key), player.getInventory().items());
    }

    @Test
    void alphabeticalListCannotBeChangedByCaller() {
        Player player = new Player(left);
        player.take(new Key(new NameSet("shell key"), "A key.", "shell"));
        assertThrows(UnsupportedOperationException.class, () -> player.getInventory().alphabetical().clear());
    }

    @Test
    void inventoryFindsItemsByNameOrAlias() {
        Player player = new Player(left);
        Key key = new Key(new NameSet("shell key", "key"), "A key.", "shell");
        player.take(key);
        assertSame(key, player.getInventory().find("KEY").get());
        assertFalse(player.getInventory().find("trident").isPresent());
    }

    @Test
    void removedItemIsNoLongerCarried() {
        Player player = new Player(left);
        Key key = new Key(new NameSet("shell key"), "A key.", "shell");
        player.take(key);
        assertTrue(player.getInventory().remove(key));
        assertTrue(player.getInventory().isEmpty());
        assertFalse(player.getInventory().remove(key));
    }

    @Test
    void takingAnArtifactAddsItsClueToTheJournal() {
        Player player = new Player(left);
        player.take(new Artifact(new NameSet("tablet"), "A tablet.", "A clue."));
        assertEquals("tablet", player.getJournal().entries().get(0).getTitle());
    }

    @Test
    void inventoryListCannotBeChangedByCaller() {
        Player player = new Player(left);
        assertThrows(UnsupportedOperationException.class, () -> player.getInventory().items().clear());
    }
}
