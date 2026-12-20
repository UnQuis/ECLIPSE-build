# Block Search

A Mindustry mod that puts a search box at the top of the build menu. Type part of a block's name and the menu shows
the matching blocks from every tab, in the order the tabs list them.

- Words can come in any order: "titanium conveyor" and "conveyor titan" both find the Titanium Conveyor.
- Click a result, or press Enter for the first one, to pick it. The menu then jumps to that block's tab with it
  selected.
- Hover a result to see its info, as in the normal menu.
- Escape clears the search.
- Only blocks you have unlocked and can build on the current map are listed. Blocks from other mods are found too.

## Installing

You need Mindustry v8, build 160 or newer. The mod runs on PC and Android.

1. In the game, open Mods → Browse and search for Block Search.
2. Or download `BlockSearch.jar` from [Releases](../../releases/latest), then use Mods → Import Mod → Import File.

Restart the game after installing. The mod only changes your own screen, so you can use it on any server and other
players don't need it.

## With ECLIPSE

Block Search is built into [ECLIPSE](https://github.com/palle00/ECLIPSE-build), where Settings → ECLIPSE can turn it
off. When ECLIPSE is installed and enabled, this mod does nothing, so having both is fine.

## Source

The code is kept in ECLIPSE's repository, in
[`src/eclipse/qol/blocksearch`](https://github.com/palle00/ECLIPSE-build/tree/main/src/eclipse/qol/blocksearch), and
copied here for each release, so pull requests belong there. Report bugs in this repository's [Issues](../../issues).

To build it yourself, run `./gradlew dist` with JDK 17 to 23. It writes `build/libs/BlockSearch.jar` for desktop and
Android. The Android part needs the Android SDK (`ANDROID_HOME`), or pass `-Pd8Jar=<d8.jar or r8.jar>` and
`-PandroidJar=<android.jar>`. `./gradlew jar` builds a desktop-only jar without it.

## License

Block Search is part of ECLIPSE and shares its license.

ECLIPSE, Copyright (C) 2026 palle00

This program is free software: you can redistribute it and/or modify it under the terms of the GNU General Public License as published by the Free Software Foundation, version 3. It is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See [LICENSE](LICENSE) for the full text.

**Additional term (GPL-3.0 section 7(b)):** If you distribute this work, or any work based on it, you must credit palle00 as the original author of ECLIPSE, with a link to https://github.com/palle00/ECLIPSE-build. The credit must be placed where users can reasonably see it, such as the mod description, the mod's download page, or its README.
