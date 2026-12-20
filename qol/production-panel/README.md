# Production Panel

A Mindustry mod that shows what your base makes and uses. Press O, or open it from the pause menu, for four tabs:

- Overview: power, shortages and stopped machines at a glance, the stopped ones grouped by block and reason.
- Resources: every item and liquid your base makes or uses per second, sortable, with a one-minute graph, which of
  your machines make and use it, and totals since the map was loaded.
- Chains: the whole production chain of any item for a rate you pick, drawn as a flow: which machines, how many of
  them, and what goes in.
- Power: made, used and stored, how much of the demand is met, a one-minute graph, and every generator and consumer.

It also adds:

- K marks every stopped machine on the map with a frame coloured by the reason and the icon of what it is missing. On
  phones the Overview tab turns the marks on and off.
- While you place a machine next to one that feeds it (or that it feeds), it shows how many suppliers keep one
  consumer running.
- While you place a heater, it shows how much heat the block in front of it would get and how much that block needs.

The placement hints need a mouse, so they only show on desktop. The keys can be changed in Settings → Controls, under
Production Panel. Machines, drills and generators from other mods are counted too.

## Installing

You need Mindustry v8, build 160 or newer. The mod runs on PC and Android.

1. In the game, open Mods → Browse and search for Production Panel.
2. Or download `ProductionPanel.jar` from [Releases](../../releases/latest), then use Mods → Import Mod → Import File.

Restart the game after installing. The mod only changes your own screen, so you can use it on any server and other
players don't need it.

## With ECLIPSE

The Production Panel is built into [ECLIPSE](https://github.com/palle00/ECLIPSE-build), which also teaches it its
universal machines and links it to the Codex. When ECLIPSE is installed and enabled, this mod does nothing, so having
both is fine.

## Source

The code is kept in ECLIPSE's repository, in
[`src/eclipse/qol/production`](https://github.com/palle00/ECLIPSE-build/tree/main/src/eclipse/qol/production), and
copied here for each release, so pull requests belong there. Report bugs in this repository's [Issues](../../issues).

To build it yourself, run `./gradlew dist` with JDK 17 to 23. It writes `build/libs/ProductionPanel.jar` for desktop
and Android. The Android part needs the Android SDK (`ANDROID_HOME`), or pass `-Pd8Jar=<d8.jar or r8.jar>` and
`-PandroidJar=<android.jar>`. `./gradlew jar` builds a desktop-only jar without it.

## License

The Production Panel is part of ECLIPSE and shares its license.

ECLIPSE, Copyright (C) 2026 palle00

This program is free software: you can redistribute it and/or modify it under the terms of the GNU General Public License as published by the Free Software Foundation, version 3. It is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See [LICENSE](LICENSE) for the full text.

**Additional term (GPL-3.0 section 7(b)):** If you distribute this work, or any work based on it, you must credit palle00 as the original author of ECLIPSE, with a link to https://github.com/palle00/ECLIPSE-build. The credit must be placed where users can reasonably see it, such as the mod description, the mod's download page, or its README.
