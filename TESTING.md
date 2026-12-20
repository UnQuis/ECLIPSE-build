# Testing ECLIPSE

The tests run the real game headless (no window, no sound) with ECLIPSE loaded, build small worlds, run them for a few
seconds of game time and check what happened. They use JUnit 5 through Gradle; there is nothing else to install.

## Running the tests

You need:

- A JDK that Gradle 8.12 runs on: **17 to 23**. If your default Java is newer, point `JAVA_HOME` at an older one.
- **Python 3** as `python3`: the build runs `.github/scripts/prepare_build.py` before compiling (as CI does).
- An internet connection the first time: the tests run on the real Mindustry jar, which Gradle downloads into `run/`
  (about 90 MB, once; `runClient` uses the same file).

| To | Run |
|---|---|
| Run every test | `./gradlew test` (Windows: `gradlew test`) |
| Run one class | `./gradlew test --tests eclipse.setup.MineralsTest` |
| Run one test | `./gradlew test --tests "eclipse.setup.MineralsTest.noMachineMakesAMineral"` |
| Run by name | `./gradlew test --tests "*Codex*"` |
| Run again without changes | add `--rerun` (Gradle skips a test run whose inputs didn't change) |

A failure prints its message and stack trace in the console. The full report, every test with its time and output,
is `build/reports/tests/test/index.html`. In an IDE, run a test class like any JUnit 5 test, with the project folder
as the working folder (the tests read `assets/`, `src/` and `test/fixtures/` from there).

The whole suite takes under a minute. Most of it is the Codex build examples (one test each) and the planet sectors.

## Where tests go

`test/` mirrors `src/`: a test of something in `src/eclipse/<package>/` goes in `test/eclipse/<package>/`, in the same
package, named after its subject with `Test` at the end.

| Folder | What it checks |
|---|---|
| `eclipse/test/` | `TestGame`, the one shared setup (no tests) |
| `eclipse/` | `SaveCompatibilityTest`: every building survives a save; 1.1 saves and schematics still load |
| `eclipse/content/` | `ContentRulesTest`: design rules for all content (costs, research, menus, components, uses); `AssetsTest`: sprites and texts |
| `eclipse/content/machines/` | Universal machines (`RecipeCrafterTest`) and chemistry: the energy rules, output sides, gases, catalysts, filters |
| `eclipse/content/<kind>/` | Augments, cores, drills, logistics, planets, power, support, transport, turrets, units: one class per area |
| `eclipse/setup/` | Minerals, faction waves, translations |
| `eclipse/systems/` | Milestones, corrosion, crash log, enemy mining |
| `eclipse/qol/` | The features also published as mods of their own ([qol/README.md](qol/README.md)): machine status, production statistics, recipe chains, the Upgrade Section, block search, turret statistics; `QolBoundaryTest` keeps their code free of the rest of ECLIPSE |
| `eclipse/ui/`, `eclipse/logic/`, `eclipse/world/` | The Codex, interface helpers, logic instructions, ore generation |
| `fixtures/` | A save, its expected contents and a schematic made with ECLIPSE 1.1 |
| `eclipse/tools/` | Developer tools, not tests (see below) |

A rule that holds for all content of a kind (every building has a cost, every ore drops a mineral) belongs in the
class for that rule, not in a test per block. When you add content, the content-wide tests check it without you
writing anything: its sprites, texts, research, menu place, its Codex build example running at its stated rate, and
that it comes back from a save unchanged.

## Writing a test

A test from `ChemistryTest`, imports left out:

```java
package eclipse.content.machines;

class ChemistryTest{

    @BeforeAll
    static void boot(){
        TestGame.boot(); //once per test run; every test class calls it
    }

    @Test
    void aFlareStackBurnsWhatArrives(){
        world(12, 12);                                    //a fresh 12x12 stone world
        RecipeBuild flare = (RecipeBuild)place(FlareStack.flareStack, 5, 5);
        liquidSource(4, 5, methane);                      //sandbox sources feed it
        place(Blocks.powerSource, 6, 5);
        step(600);                                        //ten seconds of game time
        assertTrue(flare.efficiency > 0f, () -> "stopped: " + MachineStatus.of(flare).text());
    }
}
```

`TestGame` (with `import static eclipse.test.TestGame.*`) has everything a test needs:

| Method | Does |
|---|---|
| `boot()` | Starts the game and loads ECLIPSE the way the game loads a mod (its `assets/` as the mod's files). Runs once per JVM. |
| `world(w, h)` | A fresh flat stone world: no waves, no units, empty teams, the same random seed every time. Call it at the start of every test that needs a world. |
| `place(block, x, y[, rotation[, team]])` | Places a block (the player's team unless given) and returns its building. Rotation 0 faces east. |
| `itemSource`, `liquidSource` | Sandbox sources that give one item or liquid. |
| `step(ticks)` | Runs the game: 60 ticks are one second. |
| `readProperties(file)` | Reads a `.properties` file (bundles, translations). |

Guidelines:

- **One behaviour per test**, named as a sentence: `aFilterSpeedsTheMachineUpByHalf`, not `testFilter2`.
- **Say what was measured** in assertion messages (`"silicon per cycle"`, `() -> "stopped: " + status.text()`), so a
  failure reads without opening the test.
- **Build the smallest world that shows the behaviour** and run it for as few seconds as it needs.
- **Test what a player would see**, through the game: a machine's output, its status, what a save gives back. Read
  production code's own answers (`MachineIO`, `MachineStatus`, `Recipe`) instead of re-deriving them.
- **A content-wide rule collects every offender** and fails once with the whole list.
- **Put fixed rule data next to the rule**, with a comment saying why (see `ContentRulesTest.intermediates`).

Things that bite:

- **No content in static fields.** JUnit loads a test class before `@BeforeAll` runs, so
  `static Item cu = Items.copper` is `null`. Assign such fields in `@BeforeAll`, or build tables inside a method.
- **Units need a core.** The game only indexes a team's units, and enemies only target a team, while it has a core.
  Place one (`place(Blocks.coreShard, 5, 5)`) when units must find each other.
- **Size counts.** `place` takes a block's centre; a 2x2 block at (10, 10) covers 10 to 11, a 3x3 covers 9 to 11.
  Feeders must touch the block, and outputs need somewhere to go or the machine stops when full.
- **Content is shared by every test**, and can't be reloaded. A test that changes content (as
  `aPastedRecipeThatMovedClearsTheMachineAndNamesWhereItWent` does) must undo it in a `finally`.
- **The game never ends in a test world** (`canGameOver` is off), and the texts are always English.

`TestGame` also loads `DependentMod`, a stand-in for another mod built on ECLIPSE's mineral API, so `MineralsTest` can
check that API the way a real mod uses it.

## Files the tests keep up to date

`TranslationsTest` checks `assets/Languages/translation_blueprint.properties` against the loaded game. When content
texts change, the test rewrites the file and fails once with a message; look at the diff and commit it.

## Developer tools

`test/eclipse/tools/` holds programs that run the game headless like the tests, through Gradle:

| Task | Does |
|---|---|
| `./gradlew showcaseMap` | Regenerates the ECLIPSE Showcase map shipped in the mod (`assets/maps/eclipse-showcase.msav`), then reloads it and fails if a machine is idle or missing from it |
| `./gradlew contentSheet` | Draws every ECLIPSE item, liquid, block and unit with its name (`steam/eclipse-content.png`) and lists them all (`CONTENTS.md`) |

## What the tests can't check

- **Drawing and the interface.** Nothing is rendered: animations, sprites on screen and dialog layouts are not tested
  (`AssetsTest` only checks the sprite files exist and that windows in crafter sprites are filled from below). The
  interface is tested through its logic (`InterfaceTest`, `CodexTest`), not its screens.
- **Multiplayer and phones.** The tests run single-player on desktop Java; network sync and Android are not covered.
  Build the release jar with its Android part and try it in the game before a release.
- **Balance as it feels.** The rules check numbers against each other (no free heat, metal per ore), not whether the
  game is fun.
- **Conduit throughput.** Conveyor tiers are measured, but liquid flow is too fast for any vanilla block to count.

CI builds the mod on every push and pull request but doesn't run the tests: run them before opening a pull request.
