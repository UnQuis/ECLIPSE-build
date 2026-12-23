# Turret Stats

A Mindustry mod that adds three bars to every turret's info panel: damage per second over the last 5 seconds, enemies
killed, and total damage dealt. It works on vanilla turrets and on turrets from other mods.

- Splash damage, fragments, lightning and anything else a turret's shots release count for that turret.
- Damage to shields counts too.
- The numbers start from zero each time a map is loaded.

## Installing

You need Mindustry v8, build 160 or newer. The mod runs on PC and Android.

1. In the game, open Mods → Browse and search for Turret Stats.
2. Or download `TurretStats.jar` from [Releases](../../releases/latest), then use Mods → Import Mod → Import File.

Restart the game after installing. The mod only changes your own screen, so you can use it on any server and other
players don't need it.

## With ECLIPSE

Turret Stats is built into [ECLIPSE](https://github.com/palle00/ECLIPSE-build). When ECLIPSE is installed and enabled,
this mod does nothing, so having both is fine.

## Source

The code is kept in ECLIPSE's repository, in
[`src/eclipse/qol/turretstats`](https://github.com/palle00/ECLIPSE-build/tree/main/src/eclipse/qol/turretstats), and
copied here for each release, so pull requests belong there. Report bugs in this repository's [Issues](../../issues).

To build it yourself, run `./gradlew dist` with JDK 17 to 23. It writes `build/libs/TurretStats.jar` for desktop and
Android. The Android part needs the Android SDK (`ANDROID_HOME`), or pass `-Pd8Jar=<d8.jar or r8.jar>` and
`-PandroidJar=<android.jar>`. `./gradlew jar` builds a desktop-only jar without it.

## License

Turret Stats is part of ECLIPSE and shares its license.

ECLIPSE, Copyright (C) 2026 palle00

This program is free software: you can redistribute it and/or modify it under the terms of the GNU General Public License as published by the Free Software Foundation, version 3. It is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See [LICENSE](LICENSE) for the full text.

**Additional term (GPL-3.0 section 7(b)):** If you distribute this work, or any work based on it, you must credit palle00 as the original author of ECLIPSE, with a link to https://github.com/palle00/ECLIPSE-build. The credit must be placed where users can reasonably see it, such as the mod description, the mod's download page, or its README.
