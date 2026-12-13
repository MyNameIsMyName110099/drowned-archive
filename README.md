# The Drowned Archive

A text-based adventure game that runs in the console, written in Java for my Java 2 final project.

You play as a mermaid archaeologist. Your people are dying and nobody knows why, so you
dive into ancient sunken ruins to find out what happened. Each ruin is a grid of chambers
to explore, with murals, tablets and relics that slowly reveal the story.

## Current progress
- [x] Verb-noun command parser (`swim north`, `look at the mural`, `examine tablet`)
- [x] `help` command and friendly messages for commands the game doesn't understand
- [x] Three ruins, each a 2D array map: **The Coral Gate** (8 chambers), **The Sunken
      Library** (7) and **The Drowned Archive** (7)
- [x] Swimming between chambers, looking around (`look north`) and examining things
- [x] Items and inventory (`take`, `use`), artifacts and a journal
- [x] Sealed doors that open with a key (`use key` or `open door`)
- [x] Turn-based combat, a corrupted boss at the end of each ruin, and the mastermind,
      Ysolde, whose ward only breaks for the right artifact
- [x] Endings: the final win, a better ending for finding every clue, and death
- [x] Save system (`save` and `load`)
- [x] A time-based event: the glowlantern's light runs out as you swim through the dark
      final ruin

## The story
Each ruin ends with a boss. Beating it shows how that chapter ends and takes you down into
the next ruin, rested (back to full health) and carrying everything you found. Six
artifacts are hidden across the three ruins; each one adds a clue to your journal, and the
clues slowly reveal who is behind the corruption. Find all six before the final fight for
the better ending.

The last ruin, the Drowned Archive, is pitch dark. At its gate you find a glowlantern
with 3 hours of light. Every swim takes 10 minutes of dive time (a `java.time.Duration`,
not the real clock), and the lantern warns you at half and at a quarter. Once it goes out,
something in the dark hurts you on every swim. The intended route uses well under half.

## Hints (no spoilers)
- Examine everything. Most clues are in the walls, not on the floor.
- Before a boss, make sure you're carrying your strongest weapon and some healing.
- `look north` (or any direction) is free: it never uses lantern light.
- A boss that seems impossible to hurt probably needs something from elsewhere in its ruin.
- Save before a big fight. If you lose, start the game again and type `load`.

## How to play
| Command | What it does |
|---|---|
| `swim <direction>` | Swim north, south, east or west. Just `n`, `s`, `e`, `w` works too. |
| `look` | Describe the chamber you're in. |
| `look <direction>` | Peek that way without swimming, like `look north`. |
| `look <thing>` / `examine <thing>` | Take a closer look at something in the chamber or in your bag. |
| `take <item>` | Pick something up. A creature won't let you take things from its chamber. |
| `use <item>` | Use something you're carrying, like `use key on door`, `use kelp` or `use lantern` (`use torch` works too). |
| `open door` | Open a sealed door, if you carry its key (same as `use key`). |
| `close <thing>` | Close something. Doors are best left open down here. |
| `attack <creature>` | Hit a creature. It hits back if it's still standing. |
| `inventory` (or `i`) | List what you're carrying (A–Z), your health, and your lantern's light. |
| `journal` (or `j`) | Read the clues you've found. |
| `save` | Save your dive to `saves/drowned-archive.sav`. |
| `load` (or `restore`) | Go back to where you last saved. |
| `help` | List the commands. |
| `quit` | Leave the game. |

## Running it
**Eclipse:** File > Import > General > Existing Projects into Workspace, pick this folder,
then right-click `src/drownedarchive/Main.java` > Run As > Java Application.

**Command line** (from this folder):
```
javac -proc:none -cp "lib/*" -d out -sourcepath src src/drownedarchive/Main.java
java -cp "out;src;lib/*" drownedarchive.Main
```
(`src` is on the classpath so Java can find `log4j2.xml`. On macOS or Linux, use `:` instead of `;`.)

## Logging
The game logs to the flat file `logs/drowned-archive.log` using Log4j 2 (jars are in `lib/`, settings
are in `src/log4j2.xml`). It records when a session starts and ends, commands the parser rejected,
and errors with their stack traces. Nothing is logged to the console, so the game text
stays clean. The `logs/` folder isn't committed.

## Saving
A save is a short text file holding the commands you typed. The game has no randomness, so
`load` plays those commands again on freshly built ruins and ends up in exactly the same
place. It checks the file first (header, version, size and every line) and only switches
over if the whole save replays cleanly; a damaged or out-of-date save gives a message and
leaves your current game alone. Saves are written to a temporary file and then moved into
place, so a failed save never breaks the old one. The `saves/` folder isn't committed.

## Tests
390 JUnit 5 tests (JUnit is included with Eclipse). In Eclipse, right-click the `test`
folder > Run As > JUnit Test.

## Project structure
```
src/drownedarchive/
  Main.java             starts the game; top-level error handling (try-catch-finally)
  GameEngine.java       game loop; turns each command into what happens next
  Expedition.java       the run through the ruins: which ruin you're in, moving on to the next
  TextWrap.java         wraps long text to fit the console
  command/              the verb-noun parser (Verb, Command, CommandParser)
  Outcome.java          playing, won, lost or quit
  world/                the map (Direction, Ruin with its Chamber inner class, NameSet, RuinLibrary)
  character/            Combatant, the Player (with its Inventory inner class), Journal, creatures
                        (SeaCreature, CorruptedWarrior, and Mastermind for the final boss)
  item/                 Item and its kinds: Artifact, Weapon, HealingKelp, Key, Glowlantern
  save/                 SaveFile (reads and writes the save) and SaveException
src/log4j2.xml          logging settings
lib/                    Log4j 2 jars
test/drownedarchive/    JUnit tests, same layout as src
```

All of the story text for the ruins lives in `world/RuinLibrary.java`, along with the
combat numbers (damage, health, healing) for each ruin. When the game starts, `Expedition`
checks that the ruins can actually be finished (every ruin has one boss and an ending, the
mastermind's ward breaker exists), so a mistake in the story data shows up straight away.

Items sort two ways: `Item` implements `Comparable` (A–Z by name, used by `inventory`), and
`Item.BY_WEAPON_DAMAGE` is a `Comparator` the player uses to pick their strongest weapon. The
comments in `item/Item.java` explain the difference.

Damage is fixed rather than random, so a fight is a puzzle: find the right weapon and some
healing before taking on the boss. The fights are balanced so the intended route wins, and
so a player who wasted their healing can still finish (there's no way back up to an earlier
ruin). `CampaignTest` plays all three ruins to check this. `world` and `character` refer to each other
(a chamber holds a creature, the player stands in a chamber); that's intentional.

Code sticks to Java 8 features to match the course textbook.
