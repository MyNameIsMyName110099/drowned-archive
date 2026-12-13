package drownedarchive.save;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import org.junit.jupiter.api.Test;

/*
 * A save is a list of commands replayed on the ruins, so a save made before the story
 * content changed would replay into different ruins. This test notices any change to the
 * content file and fails until SaveFile.VERSION is bumped (so old saves are refused) and
 * the two constants below are updated to match.
 */
class SaveVersionTest {

    private static final int VERSION_FOR_THIS_CONTENT = 1;
    private static final String CONTENT_HASH = "5d7eb400d562c87f9449d675a5104f60aa2aded5e0249bbc87f7dd6a0bb610af";

    // Line endings are ignored, so a checkout on Windows and on macOS hash the same.
    private static String contentHash() throws IOException, NoSuchAlgorithmException {
        byte[] bytes = Files.readAllBytes(Paths.get("src", "drownedarchive", "world", "RuinLibrary.java"));
        String text = new String(bytes, StandardCharsets.UTF_8).replace("\r", "");
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
        StringBuilder hex = new StringBuilder();
        for (byte b : digest) {
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    }

    @Test
    void saveVersionMatchesTheStoryContent() throws IOException, NoSuchAlgorithmException {
        assertEquals(CONTENT_HASH, contentHash(),
                "The story content changed. Bump SaveFile.VERSION, then update VERSION_FOR_THIS_CONTENT "
                + "and CONTENT_HASH in this test.");
        assertEquals(VERSION_FOR_THIS_CONTENT, SaveFile.VERSION,
                "SaveFile.VERSION changed: update VERSION_FOR_THIS_CONTENT and CONTENT_HASH here.");
    }
}
