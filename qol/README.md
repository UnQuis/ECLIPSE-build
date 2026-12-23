# QOL mods

Five of ECLIPSE's interface features are also published as mods of their own, for players who don't play with ECLIPSE.
Each one has its own GitHub repository, so it can be found in the game's Mod Browser.

- Block Search, from `src/eclipse/qol/blocksearch`: a search box above the build menu.
- Live Map, from `src/eclipse/qol/livemap`: zoom far into the map screen and it turns into the live game.
- Line Upgrader, from `src/eclipse/qol/lineupgrader`: ECLIPSE's Upgrade Section.
- Turret Stats, from `src/eclipse/qol/turretstats`: DPS, kills and damage bars on every turret.
- Production Panel, from `src/eclipse/qol/production`: the production panel (O), the stopped-machine marks (K) and the
  placement hints for supplier ratios and heat.

## How it fits together

The code exists once, in `src/eclipse/qol`, and ECLIPSE uses it like any of its own code. The repositories are written
from it by `sync.py`; nobody edits them by hand.

- A feature's folder may only use the game, its own folder and `qol/common`. `QolBoundaryTest` fails on anything else.
  What only ECLIPSE has is plugged in from outside, set in `EclipseMod`:
  - settings and Controls sections: `BlockSearch.enabled`, `LiveMap.enabled`, `PlacementHints.enabled`,
    `MachineStatus.install(setting)`, and the category passed to `UpgradePlanner.init`, `ProductionDialog.registerKey`
    and `StallOverlay.registerKey`;
  - the production data: universal machines implement `MachineIO.Jobs`, their buildings `MachineIO.Working` and
    `MachineStatus.Explained` (the Chemical Reactor `MachineIO.Extra` and `Explained`), the Geothermal Heat Tap
    `PlacementHints.PlacedHeat`, and `RecipeTree.usable` adds the rules for Erekir-only recipes and minerals;
  - the panel's links and lists: `ProductionDialog.pages` (the Codex), `listed` and `chainBlocks`, and
    `MachineStatus.barOn` for the status bar on ECLIPSE's crafters;
  - the look: `QolStyles` and `QolWidgets` are the base of `EclipseStyles` and `EclipseWidgets`, and
    `QolFonts.provider` is ECLIPSE's sharp text. A mod of its own uses the game's fonts instead.
- Each folder has a `<Name>Mod` class, the main class of the mod of its own. It does nothing when ECLIPSE is installed
  and enabled (`Standalone.eclipseRunning`), so a feature never runs twice. ECLIPSE is a soft dependency of every QOL
  mod, which makes the game load it first.
- `sync.py` renames the packages: `eclipse.qol.<package>` becomes `eclipseqol.<package>`, and the `qol/common` classes
  a mod uses become `eclipseqol.<package>.common`. The game loads every mod's classes through one shared class loader,
  so two installed mods must never contain a class with the same name. With separate packages, one QOL mod can't end
  up running another's copy of a class, or ECLIPSE's.
- The features keep using ECLIPSE's texts. `sync.py` copies the entries their code names from
  `assets/bundles/bundle.properties`, and from each translation in `assets/Languages` that has them, into the mod's
  `assets/bundles`.

## This folder

- `<mod>/mod.hjson`: the mod's name, description and version. `main` names its package as
  `eclipseqol.<package>.<Class>`, which is how `sync.py` knows which folder to copy. `hidden: true` keeps the mod out
  of the mod list servers compare, so players can join servers without it.
- `<mod>/README.md`: the repository's README, for players.
- `<mod>/bundle.properties` (optional): English texts only the mod of its own needs, such as its Controls section name.
- `template/`: what every repository shares. A Gradle build that makes one jar for desktop and Android, a GitHub
  Actions workflow, and the `.gitignore` (stored as `gitignore` so it doesn't apply here).
- `sync.py`: writes the repositories.

## Making a release

1. Change the code in `src/eclipse/qol` and run the tests (`gradlew test`, see [TESTING.md](../TESTING.md)).
2. Raise `version` in `qol/<mod>/mod.hjson`.
3. Run `python qol/sync.py`. It writes every repository into `../qol-mods/<mod>`, or into the folder you give it. Each
   repository's `src/` and `assets/` are written fresh; its `.git` is left alone.
4. In the repository, build the jar with `gradlew dist -Pd8Jar=<r8.jar> -PandroidJar=<android.jar>` (the same tools
   `build.ps1` uses) and try it in the game, on its own and next to ECLIPSE.
5. Commit, tag the commit `v<version>` and push both. The workflow builds the jar and attaches it to a release for
   that tag, and the Mod Browser installs the latest release. A repository only shows up in the Mod Browser once it
   has the `mindustry-mod` topic on GitHub.

## Adding a feature

Move it into its own folder under `src/eclipse/qol`, take out everything `QolBoundaryTest` reports, and turn ECLIPSE's
own touches into hooks that `EclipseMod` sets. Add a `<Name>Mod` like the others, then a `qol/<mod>` folder with
`mod.hjson` and `README.md`, and run `sync.py`.
