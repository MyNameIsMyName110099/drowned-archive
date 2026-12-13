package drownedarchive.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import drownedarchive.character.CorruptedWarrior;
import drownedarchive.character.SeaCreature;
import drownedarchive.item.Key;

class RuinTest {

    // Layout used by most tests (row 0 is north):
    //   [hall ] [ -- ]
    //   [gate ] [yard]
    private Ruin ruin;
    private Ruin.Chamber hall;
    private Ruin.Chamber gate;
    private Ruin.Chamber yard;

    @BeforeEach
    void buildRuin() {
        ruin = new Ruin("Test Ruin", 2, 2);
        hall = ruin.addChamber(0, 0, "Hall", "A long hall.");
        gate = ruin.addChamber(1, 0, "Gate", "A broken gate.");
        yard = ruin.addChamber(1, 1, "Yard", "An open yard.");
    }

    @Test
    void neighbourReturnsAdjacentChamber() {
        assertEquals(Optional.of(hall), gate.neighbour(Direction.NORTH));
        assertEquals(Optional.of(yard), gate.neighbour(Direction.EAST));
        assertEquals(Optional.of(gate), yard.neighbour(Direction.WEST));
    }

    @Test
    void neighbourIsEmptyAtGridEdge() {
        assertFalse(gate.neighbour(Direction.SOUTH).isPresent());
        assertFalse(gate.neighbour(Direction.WEST).isPresent());
        assertFalse(hall.neighbour(Direction.NORTH).isPresent());
    }

    @Test
    void neighbourIsEmptyForSolidRock() {
        assertFalse(hall.neighbour(Direction.EAST).isPresent());
        assertFalse(yard.neighbour(Direction.NORTH).isPresent());
    }

    @Test
    void exitsListsOnlyOpenDirectionsInOrder() {
        assertEquals(Arrays.asList(Direction.NORTH, Direction.EAST), gate.exits());
        assertEquals(Arrays.asList(Direction.SOUTH), hall.exits());
    }

    @Test
    void exitsCannotBeChangedByCaller() {
        assertThrows(UnsupportedOperationException.class, () -> gate.exits().clear());
    }

    @Test
    void addChamberOutsideGridThrows() {
        assertThrows(IllegalArgumentException.class, () -> ruin.addChamber(2, 0, "X", "x"));
        assertThrows(IllegalArgumentException.class, () -> ruin.addChamber(0, -1, "X", "x"));
    }

    @Test
    void addChamberTwiceInSameCellThrows() {
        assertThrows(IllegalStateException.class, () -> ruin.addChamber(0, 0, "Again", "again"));
    }

    @Test
    void addChamberWithMissingTextThrows() {
        assertThrows(IllegalArgumentException.class, () -> ruin.addChamber(0, 1, null, "text"));
        assertThrows(IllegalArgumentException.class, () -> ruin.addChamber(0, 1, "Title", "  "));
    }

    @Test
    void featureLookupIgnoresCaseAndSpaces() {
        gate.addFeature("Statue", "A statue of a mermaid queen.");
        assertEquals(Optional.of("A statue of a mermaid queen."), gate.feature("  sTaTuE "));
    }

    @Test
    void featureCanBeFoundByAlias() {
        gate.addFeature("tablets", "Old tablets.", "tablet");
        assertEquals(Optional.of("Old tablets."), gate.feature("tablet"));
        assertEquals(Optional.of("Old tablets."), gate.feature("tablets"));
    }

    @Test
    void unknownFeatureIsEmpty() {
        assertFalse(gate.feature("statue").isPresent());
        assertFalse(gate.feature(null).isPresent());
    }

    @Test
    void featureNamesListMainNamesInOrderWithoutAliases() {
        gate.addFeature("statue", "s");
        gate.addFeature("tablets", "t", "tablet");
        assertEquals(Arrays.asList("statue", "tablets"), gate.featureNames());
    }

    @Test
    void addFeatureWithMissingNameOrTextThrows() {
        assertThrows(IllegalArgumentException.class, () -> gate.addFeature(null, "text"));
        assertThrows(IllegalArgumentException.class, () -> gate.addFeature(" ", "text"));
        assertThrows(IllegalArgumentException.class, () -> gate.addFeature("door", null));
    }

    @Test
    void duplicateFeatureNameThrows() {
        gate.addFeature("mural", "first");
        assertThrows(IllegalStateException.class, () -> gate.addFeature("Mural ", "second"));
        assertThrows(IllegalStateException.class, () -> gate.addFeature("painting", "third", "mural"));
    }

    @Test
    void allChambersListsEveryChamberRowByRow() {
        assertEquals(Arrays.asList(hall, gate, yard), ruin.allChambers());
    }

    @Test
    void startChamberIsTheOneMarkedStart() {
        ruin.setStart(gate);
        assertSame(gate, ruin.getStart());
    }

    @Test
    void startCannotBeAChamberFromAnotherRuin() {
        Ruin other = new Ruin("Other", 1, 1);
        Ruin.Chamber stranger = other.addChamber(0, 0, "Elsewhere", "Somewhere else.");
        assertThrows(IllegalArgumentException.class, () -> ruin.setStart(stranger));
    }

    @Test
    void startCanOnlyBeSetOnce() {
        ruin.setStart(gate);
        assertThrows(IllegalStateException.class, () -> ruin.setStart(hall));
    }

    @Test
    void startBeforeItIsSetThrows() {
        assertThrows(IllegalStateException.class, ruin::getStart);
    }

    @Test
    void rejectsZeroOrNegativeSize() {
        assertThrows(IllegalArgumentException.class, () -> new Ruin("Bad", 0, 3));
        assertThrows(IllegalArgumentException.class, () -> new Ruin("Bad", 3, -1));
    }

    @Test
    void rejectsMissingName() {
        assertThrows(IllegalArgumentException.class, () -> new Ruin(" ", 1, 1));
    }

    private static Key shellKey() {
        return new Key(new NameSet("shell key", "key"), "A key.", "shell");
    }

    @Test
    void addedItemIsListedInTheChamber() {
        Key key = shellKey();
        gate.addItem(key);
        assertEquals(Arrays.asList(key), gate.items());
    }

    @Test
    void takenItemLeavesTheChamber() {
        Key key = shellKey();
        gate.addItem(key);
        assertEquals(Optional.of(key), gate.takeItem("KEY"));
        assertTrue(gate.items().isEmpty());
    }

    @Test
    void takingAMissingItemIsEmpty() {
        assertFalse(gate.takeItem("key").isPresent());
    }

    @Test
    void findItemLeavesItInTheChamber() {
        gate.addItem(shellKey());
        assertTrue(gate.findItem("shell key").isPresent());
        assertEquals(1, gate.items().size());
    }

    @Test
    void itemNameClashingWithAFeatureThrows() {
        gate.addFeature("key", "A carved key shape.");
        assertThrows(IllegalStateException.class, () -> gate.addItem(shellKey()));
    }

    @Test
    void featureNameClashingWithAnItemThrows() {
        gate.addItem(shellKey());
        assertThrows(IllegalStateException.class, () -> gate.addFeature("lock", "A lock.", "key"));
    }

    @Test
    void twoItemsWithTheSameNameThrow() {
        gate.addItem(shellKey());
        assertThrows(IllegalStateException.class, () -> gate.addItem(shellKey()));
    }

    @Test
    void itemListCannotBeChangedByCaller() {
        assertThrows(UnsupportedOperationException.class, () -> gate.items().clear());
    }

    private static SeaCreature eel() {
        return new SeaCreature(new NameSet("corrupted eel", "eel"), "A black eel.", 6, 2);
    }

    @Test
    void chamberStartsWithNoCreature() {
        assertFalse(gate.creature().isPresent());
    }

    @Test
    void creaturePlacedInAChamberCanBeFoundAndRemoved() {
        SeaCreature eel = eel();
        gate.setCreature(eel);
        assertEquals(Optional.of(eel), gate.creature());
        gate.removeCreature();
        assertFalse(gate.creature().isPresent());
    }

    @Test
    void secondCreatureInAChamberThrows() {
        gate.setCreature(eel());
        assertThrows(IllegalStateException.class,
                () -> gate.setCreature(new SeaCreature(new NameSet("crab"), "A crab.", 3, 1)));
    }

    @Test
    void creatureNameClashingWithAFeatureThrows() {
        gate.addFeature("eel", "A carving of an eel.");
        assertThrows(IllegalStateException.class, () -> gate.setCreature(eel()));
    }

    @Test
    void sealedExitIsStillListedButSealed() {
        gate.sealExit(Direction.EAST, "shell");
        assertEquals(Arrays.asList(Direction.NORTH, Direction.EAST), gate.exits());
        assertTrue(gate.isSealed(Direction.EAST));
        assertFalse(gate.isSealed(Direction.NORTH));
    }

    @Test
    void sealingAnExitIntoRockThrows() {
        assertThrows(IllegalArgumentException.class, () -> hall.sealExit(Direction.EAST, "shell"));
    }

    @Test
    void sealingTheSameExitTwiceThrows() {
        gate.sealExit(Direction.EAST, "shell");
        assertThrows(IllegalStateException.class, () -> gate.sealExit(Direction.EAST, "pearl"));
    }

    @Test
    void sealingADoorAlreadySealedFromTheOtherSideThrows() {
        yard.sealExit(Direction.WEST, "shell");
        assertThrows(IllegalStateException.class, () -> gate.sealExit(Direction.EAST, "pearl"));
        assertEquals(Optional.of(Direction.WEST), yard.unseal("shell"));
    }

    @Test
    void unsealWithWrongIdLeavesItSealed() {
        gate.sealExit(Direction.EAST, "shell");
        assertFalse(gate.unseal("pearl").isPresent());
        assertTrue(gate.isSealed(Direction.EAST));
    }

    @Test
    void sealingAnExitSealsTheOtherSideToo() {
        gate.sealExit(Direction.EAST, "shell");
        assertTrue(yard.isSealed(Direction.WEST));
    }

    @Test
    void unsealingFromEitherSideOpensBoth() {
        gate.sealExit(Direction.EAST, "shell");
        yard.unseal("shell");
        assertFalse(gate.isSealed(Direction.EAST));
        assertFalse(yard.isSealed(Direction.WEST));
    }

    @Test
    void unsealWithRightIdOpensAndSaysWhichWay() {
        gate.sealExit(Direction.EAST, "shell");
        assertEquals(Optional.of(Direction.EAST), gate.unseal("shell"));
        assertFalse(gate.isSealed(Direction.EAST));
    }

    @Test
    void chapterEndIsMissingUntilSet() {
        assertFalse(ruin.getChapterEnd().isPresent());
        ruin.setChapterEnd("The ruin falls quiet.");
        assertEquals(Optional.of("The ruin falls quiet."), ruin.getChapterEnd());
    }

    @Test
    void arrivalIsOptional() {
        assertFalse(ruin.getArrival().isPresent());
        ruin.setArrival("You swim down into the dark.");
        assertEquals(Optional.of("You swim down into the dark."), ruin.getArrival());
    }

    @Test
    void blankStoryTextRejected() {
        assertThrows(IllegalArgumentException.class, () -> ruin.setChapterEnd("  "));
        assertThrows(IllegalArgumentException.class, () -> ruin.setArrival(null));
    }

    @Test
    void storyTextCanOnlyBeSetOnce() {
        ruin.setChapterEnd("Once.");
        ruin.setArrival("Once.");
        assertThrows(IllegalStateException.class, () -> ruin.setChapterEnd("Twice."));
        assertThrows(IllegalStateException.class, () -> ruin.setArrival("Twice."));
    }

    @Test
    void guardianIsFoundAnywhereInTheRuin() {
        assertTrue(ruin.guardians().isEmpty());
        CorruptedWarrior warrior = new CorruptedWarrior(new NameSet("warrior"), "A warrior.", 8, 5, "Her last words.");
        yard.setCreature(warrior);
        assertEquals(Arrays.asList(warrior), ruin.guardians());
    }

    @Test
    void everyClueEndingIsOptionalAndSetOnce() {
        assertFalse(ruin.getEveryClueEnding().isPresent());
        ruin.setEveryClueEnding("You found it all.");
        assertEquals(Optional.of("You found it all."), ruin.getEveryClueEnding());
        assertThrows(IllegalStateException.class, () -> ruin.setEveryClueEnding("Again."));
        assertThrows(IllegalArgumentException.class, () -> new Ruin("Other", 1, 1).setEveryClueEnding(" "));
    }

    @Test
    void darknessIsOptionalPositiveAndSetOnce() {
        assertFalse(ruin.isDark());
        ruin.setDarkness(2);
        assertTrue(ruin.isDark());
        assertEquals(2, ruin.getDarknessDamage());
        assertThrows(IllegalStateException.class, () -> ruin.setDarkness(3));
        assertThrows(IllegalArgumentException.class, () -> new Ruin("Other", 1, 1).setDarkness(0));
    }
}
