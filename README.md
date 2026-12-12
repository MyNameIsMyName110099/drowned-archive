# The Drowned Archive

A text-based adventure game that runs in the console, written in Java for my Java 2 final project.

You play as a mermaid archaeologist. Your people are dying and nobody knows why, so you
dive into ancient sunken ruins to find out what happened. Each ruin is a grid of chambers
to explore, with murals, tablets and relics that slowly reveal the story.

## Current progress
- [x] Verb-noun command parser (`swim north`, `look at the mural`, `examine tablet`)
- [x] `help` command and friendly messages for commands the game doesn't understand
- [x] First ruin, **The Coral Gate**: 8 chambers on a 2D array map
- [x] Swimming between chambers, looking around and examining things
- [x] Items and inventory (`take`, `use`), artifacts and a journal
- [x] A sealed vault door that opens with a key
- [x] Turn-based combat with a corrupted eel and the corrupted warrior boss
- [x] Win ending (end of chapter one) and lose ending (death)
- [ ] More ruins, the mastermind and the final reveal
- [ ] Save system

## How to play
| Command | What it does |
|---|---|
| `swim <direction>` | Swim north, south, east or west. Just `n`, `s`, `e`, `w` works too. |
| `look` | Describe the chamber you're in. |
| `look <direction>` | Peek that way without swimming, like `look north`. |
| `look <thing>` / `examine <thing>` | Take a closer look at something in the chamber or in your bag. |
| `take <item>` | Pick something up. A creature won't let you take things from its chamber. |
| `use <item>` | Use something you're carrying, like `use key on door` or `use kelp`. |
| `open door` | Open a sealed door, if you carry its key (same as `use key`). |
| `attack <creature>` | Hit a creature. It hits back if it's still standing. |
| `inventory` (or `i`) | List what you're carrying (A–Z) and your health. |
| `journal` (or `j`) | Read the clues you've found. |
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

## Tests
The tests use JUnit 5 (included with Eclipse). In Eclipse, right-click the `test` folder >
Run As > JUnit Test.

## Project structure
```
src/drownedarchive/
  Main.java             starts the game; top-level error handling (try-catch-finally)
  GameEngine.java       game loop; turns each command into what happens next
  TextWrap.java         wraps long text to fit the console
  command/              the verb-noun parser (Verb, Command, CommandParser)
  Outcome.java          playing, won, lost or quit
  world/                the map (Direction, Ruin with its Chamber inner class, NameSet, RuinLibrary)
  character/            Combatant, the Player (with its Inventory inner class), Journal, creatures
  item/                 Item and its kinds: Artifact, Weapon, HealingKelp, Key
src/log4j2.xml          logging settings
lib/                    Log4j 2 jars
test/drownedarchive/    JUnit tests, same layout as src
```

All of the story text for the ruins lives in `world/RuinLibrary.java`, along with the
combat numbers (damage, health, healing) for that ruin.

Items sort two ways: `Item` implements `Comparable` (A–Z by name, used by `inventory`), and
`Item.BY_WEAPON_DAMAGE` is a `Comparator` the player uses to pick their strongest weapon. The
comments in `item/Item.java` explain the difference.

Damage is fixed rather than random, so a fight is a puzzle: find the trident and the
healing kelp before taking on the boss. `world` and `character` refer to each other
(a chamber holds a creature, the player stands in a chamber); that's intentional.

Code sticks to Java 8 features to match the course textbook.
