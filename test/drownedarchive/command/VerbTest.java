package drownedarchive.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.Optional;

import org.junit.jupiter.api.Test;

class VerbTest {

    @Test
    void fromWordFindsEveryWordOfAVerb() {
        assertEquals(Optional.of(Verb.SWIM), Verb.fromWord("swim"));
        assertEquals(Optional.of(Verb.SWIM), Verb.fromWord("go"));
        assertEquals(Optional.of(Verb.EXAMINE), Verb.fromWord("x"));
    }

    @Test
    void itemVerbsHaveShortForms() {
        assertEquals(Optional.of(Verb.TAKE), Verb.fromWord("get"));
        assertEquals(Optional.of(Verb.TAKE), Verb.fromWord("grab"));
        assertEquals(Optional.of(Verb.INVENTORY), Verb.fromWord("i"));
        assertEquals(Optional.of(Verb.JOURNAL), Verb.fromWord("j"));
        assertEquals(Optional.of(Verb.USE), Verb.fromWord("use"));
    }

    @Test
    void fightingWordsMeanAttack() {
        assertEquals(Optional.of(Verb.ATTACK), Verb.fromWord("attack"));
        assertEquals(Optional.of(Verb.ATTACK), Verb.fromWord("fight"));
        assertEquals(Optional.of(Verb.ATTACK), Verb.fromWord("hit"));
    }

    @Test
    void fromWordIgnoresCase() {
        assertEquals(Optional.of(Verb.QUIT), Verb.fromWord("QUIT"));
    }

    @Test
    void fromWordRejectsUnknownAndNull() {
        assertFalse(Verb.fromWord("dance").isPresent());
        assertFalse(Verb.fromWord(null).isPresent());
    }

    @Test
    void onlyVerbsThatNeedANounHaveAMissingNounPrompt() {
        for (Verb verb : Verb.values()) {
            boolean required = verb.getNounRule() == NounRule.REQUIRED;
            assertEquals(required, !verb.getMissingNounPrompt().isEmpty(), verb.toString());
        }
    }

    @Test
    void everyVerbHasUsageAndHelpText() {
        for (Verb verb : Verb.values()) {
            assertFalse(verb.getUsage().isEmpty(), verb + " has no usage");
            assertFalse(verb.getHelpText().isEmpty(), verb + " has no help text");
        }
    }

    @Test
    void closeAndShutMeanClose() {
        assertEquals(Optional.of(Verb.CLOSE), Verb.fromWord("close"));
        assertEquals(Optional.of(Verb.CLOSE), Verb.fromWord("shut"));
    }
}
