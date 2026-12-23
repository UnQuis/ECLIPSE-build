# Line Upgrader

A Mindustry mod for upgrading a whole belt, conduit or wall section at once.

Select a better belt, conduit or wall in the build menu, hold Alt over an existing line or wall of the same kind and
click. The connected section lights up with a block count and a cost check, then gets ordinary replacement plans. Your
builders build them with normal costs, and belts keep the items on them.

- Belts and conduits follow one line forwards and backwards, around corners. The line stops at gaps, at other block
  types and where lines merge, so a line joining from the side is never included.
- Walls take in every wall of the same type touching the one you point at.
- Only blocks of exactly that type are upgraded, and only when the selected block can replace them (same kind and
  size).
- One click queues up to 300 blocks.
- The key can be changed in Settings → Controls, under Line Upgrader.

It needs a key held down, so it only works on desktop.

## Installing

You need Mindustry v8, build 160 or newer.

1. In the game, open Mods → Browse and search for Line Upgrader.
2. Or download `LineUpgrader.jar` from [Releases](../../releases/latest), then use Mods → Import Mod → Import File.

Restart the game after installing. The mod only adds build plans the normal way, so you can use it on any server and
other players don't need it.

## With ECLIPSE

Line Upgrader is ECLIPSE's Upgrade Section, built into [ECLIPSE](https://github.com/palle00/ECLIPSE-build) with its key
under Settings → Controls → ECLIPSE. When ECLIPSE is installed and enabled, this mod does nothing, so having both is
fine.

## Source

The code is kept in ECLIPSE's repository, in
[`src/eclipse/qol/lineupgrader`](https://github.com/palle00/ECLIPSE-build/tree/main/src/eclipse/qol/lineupgrader), and
copied here for each release, so pull requests belong there. Report bugs in this repository's [Issues](../../issues).

To build it yourself, run `./gradlew dist` with JDK 17 to 23. It writes `build/libs/LineUpgrader.jar` for desktop and
Android. The Android part needs the Android SDK (`ANDROID_HOME`), or pass `-Pd8Jar=<d8.jar or r8.jar>` and
`-PandroidJar=<android.jar>`. `./gradlew jar` builds a desktop-only jar without it.

## License

Line Upgrader is part of ECLIPSE and shares its license.

ECLIPSE, Copyright (C) 2026 palle00

This program is free software: you can redistribute it and/or modify it under the terms of the GNU General Public License as published by the Free Software Foundation, version 3. It is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See [LICENSE](LICENSE) for the full text.

**Additional term (GPL-3.0 section 7(b)):** If you distribute this work, or any work based on it, you must credit palle00 as the original author of ECLIPSE, with a link to https://github.com/palle00/ECLIPSE-build. The credit must be placed where users can reasonably see it, such as the mod description, the mod's download page, or its README.
