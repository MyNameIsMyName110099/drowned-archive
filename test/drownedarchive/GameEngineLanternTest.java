package drownedarchive;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.time.Duration;
import java.util.Collections;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import drownedarchive.item.Glowlantern;
import drownedarchive.save.SaveFile;
import drownedarchive.world.NameSet;
import drownedarchive.world.Ruin;

/* The glowlantern in a dark ruin: light runs out as you swim, and the dark hurts. */
class GameEngineLanternTest {

    // A dark ruin, row 0 north: [Hall] / [Gate: start, lantern] [Yard] (rock east of Hall).
    // The lantern holds 2 swims of light; the dark does 3 damage a swim.
    private GameEngine game;

    private static Ruin darkRuin(boolean dark) {
        Ruin ruin = new Ruin("Dark Ruin", 2, 2);
        ruin.addChamber(0, 0, "Hall", "A hall.").addFeature("mural", "A mural.");
        Ruin.Chamber gate = ruin.addChamber(1, 0, "Gate", "A gate.");
        gate.addItem(new Glowlantern(new NameSet("glowlantern", "lantern"), "A lantern.",
                Duration.ofMinutes(20), Duration.ofMinutes(10)));
        ruin.addChamber(1, 1, "Yard", "A yard.");
        ruin.setStart(gate);
        if (dark) {
            ruin.setDarkness(3);
        }
        return ruin;
    }

    @BeforeEach
    void startGame() {
        game = new GameEngine(darkRuin(true));
    }

    @Test
    void swimsUseLightOnlyInADarkRuin() {
        GameEngine lit = new GameEngine(darkRuin(false));
        lit.handle("take lantern");
        lit.handle("east");
        assertTrue(lit.handle("use lantern").contains("0h 20m"));
        game.handle("take lantern");
        game.handle("east");
        assertTrue(game.handle("use lantern").contains("0h 10m"));
    }

    @Test
    void blockedSwimUsesNoLight() {
        game.handle("take lantern");
        assertTrue(game.handle("west").contains("rock"));
        assertTrue(game.handle("use lantern").contains("0h 20m"));
    }

    @Test
    void lookExamineAndInventoryUseNoLight() {
        game.handle("take lantern");
        game.handle("look");
        game.handle("look north");
        game.handle("inventory");
        assertTrue(game.handle("use lantern").contains("0h 20m"));
    }

    @Test
    void swimWarnsAsTheLightRunsLow() {
        game.handle("take lantern");
        String reply = game.handle("east");
        assertTrue(reply.contains("dims"), reply);
    }

    @Test
    void noDamageWhileLit() {
        game.handle("take lantern");
        game.handle("east");
        game.handle("west");
        assertTrue(game.handle("inventory").contains("Health: 20/20"));
    }

    @Test
    void darknessDamagesEachSwim() {
        game.handle("take lantern");
        game.handle("east");
        game.handle("west");
        String reply = game.handle("east");
        assertTrue(reply.contains("dark"), reply);
        assertTrue(reply.contains("Health: 17/20"), reply);
    }

    @Test
    void swimmingWithoutTheLanternIsDark() {
        String reply = game.handle("east");
        assertTrue(reply.contains("Health: 17/20"), reply);
    }

    @Test
    void darknessCanKill() {
        String reply = "";
        for (int i = 0; i < 7 && game.isRunning(); i++) {
            reply = game.handle(i % 2 == 0 ? "east" : "west");
        }
        assertEquals(Outcome.LOST, game.getOutcome());
        assertTrue(reply.contains("darkness"), reply);
    }

    @Test
    void inventoryShowsTheLightLeft() {
        game.handle("take lantern");
        assertTrue(game.handle("inventory").contains("Lantern: 0h 20m of light left"));
    }

    @Test
    void loadRestoresTheLightUsed(@TempDir Path folder) {
        SaveFile saveFile = new SaveFile(folder.resolve("test.sav"));
        GameEngine saved = new GameEngine(() -> Collections.singletonList(darkRuin(true)), saveFile);
        saved.handle("take lantern");
        saved.handle("east");
        saved.handle("save");
        GameEngine later = new GameEngine(() -> Collections.singletonList(darkRuin(true)), saveFile);
        later.handle("load");
        assertTrue(later.handle("inventory").contains("Lantern: 0h 10m of light left"));
    }

    @Test
    void inventorySaysWhenTheLanternIsOut() {
        game.handle("take lantern");
        game.handle("east");
        game.handle("west");
        assertTrue(game.handle("inventory").contains("Lantern: out of light"));
    }

    @Test
    void inventoryWithoutALanternSaysNothingAboutLight() {
        assertFalse(game.handle("inventory").contains("Lantern"));
    }
}
