<sub>[ECLIPSE developer docs](README.md) › Content</sub>

# Planets

Three planets, one per enemy faction, built on Serpulo's sector layouts with terrain of their own; ECLIPSE ores on
Serpulo and premade maps; and Erekir support.

**Code** `src/eclipse/content/planets/<planet>/` &nbsp;·&nbsp; **Base class** `ContentFamily` &nbsp;·&nbsp; **Shared**
`PlanetParts`, `FactionPlanetGenerator`, `LivingFloor` &nbsp;·&nbsp; **World generation** `src/eclipse/world/`

**On this page:** [The planets](#the-planets) · [How a planet is built](#how-a-planet-is-built) ·
[Terrain that plays like vanilla](#terrain-that-plays-like-vanilla) · [Floors that move](#floors-that-move) ·
[The generator](#the-generator) · [Menus](#menus) · [Serpulo](#serpulo) · [Erekir](#erekir)

## The planets

| Planet | Faction | Its ground | `heightScl`, `waterOffset` | Sea spawn |
|---|---|---|:-:|:-:|
| **Tide**<br><sub>an ocean of islands</sub> | The Tide | <img src="../src/eclipse/content/planets/tide/environment/tide-reef-sand.png" height="32" alt=""> <img src="../src/eclipse/content/planets/tide/environment/tide-black-sand.png" height="32" alt=""> <img src="../src/eclipse/content/planets/tide/environment/tide-coral.png" height="32" alt=""> <img src="../src/eclipse/content/planets/tide/environment/tide-barnacle-rock.png" height="32" alt=""> <img src="../src/eclipse/content/planets/tide/environment/tide-lagoon.png" height="32" alt=""> <img src="../src/eclipse/content/planets/tide/environment/tide-abyss.png" height="32" alt=""> | 0.87, -0.02 | yes |
| **Hive**<br><sub>a spore jungle</sub> | The Swarm | <img src="../src/eclipse/content/planets/hive/environment/hive-spore-sand.png" height="32" alt=""> <img src="../src/eclipse/content/planets/hive/environment/hive-brood-moss.png" height="32" alt=""> <img src="../src/eclipse/content/planets/hive/environment/hive-chitin.png" height="32" alt=""> <img src="../src/eclipse/content/planets/hive/environment/hive-creep.png" height="32" alt=""> <img src="../src/eclipse/content/planets/hive/environment/hive-resin.png" height="32" alt=""> <img src="../src/eclipse/content/planets/hive/environment/hive-bile.png" height="32" alt=""> | 1.01, 0.04 | |
| **Ironhold**<br><sub>an industrial wasteland</sub> | The Dominion | <img src="../src/eclipse/content/planets/ironhold/environment/ironhold-ash.png" height="32" alt=""> <img src="../src/eclipse/content/planets/ironhold/environment/ironhold-cinder.png" height="32" alt=""> <img src="../src/eclipse/content/planets/ironhold/environment/ironhold-scorched-rock.png" height="32" alt=""> <img src="../src/eclipse/content/planets/ironhold/environment/ironhold-plating.png" height="32" alt=""> <img src="../src/eclipse/content/planets/ironhold/environment/ironhold-scrap.png" height="32" alt=""> <img src="../src/eclipse/content/planets/ironhold/environment/ironhold-magma.png" height="32" alt=""> | 1.01, 0.06 | |

The planets share Serpulo's research tree and are reached by launching from Serpulo, the way Erekir is. Only the
planet's own faction attacks there (see [Units and factions](units-and-factions.md#factionwaves)).

Each planet is a `ContentFamily` in `src/eclipse/content/planets/<planet>/<Name>Planet.java` that makes the terrain
first and then the planet. The terrain sprites go in that folder's `environment/` subfolder.

## How a planet is built

```mermaid
flowchart LR
    L["Serpulo's sector layout<br/>(the same generator)"] --> S["Swap table<br/>every Serpulo terrain block<br/>to the planet's own"]
    S --> P["The planet's sector<br/>reefs, spore jungle,<br/>scorched ground"]
    O["ECLIPSE ore pass"] --> P
    W["Sea spawn<br/>(Tide only)"] --> P
    S --> C["The planet seen<br/>from space"]
```

Every sector uses Serpulo's layouts, and a swap table turns every Serpulo terrain block into the planet's own. The new
terrain plays exactly like the vanilla terrain it stands in for, so every free-play chain still works.

## Terrain that plays like vanilla

`PlanetParts` makes terrain blocks that copy a vanilla block's gameplay:

| Method | Makes |
|---|---|
| `like(new Floor("tide-reef-sand"), Blocks.sand)` | A floor with the vanilla floor's speed, status, liquid, item drop, attributes and sounds. Sand still gives sand, water still pumps water, moss keeps its spore bonus, shale its oil. ECLIPSE's own attributes (`Biomes.cold`) are copied too. |
| `heat(floor, rock, glow)` | A heat floor (like hot rock or magma rock) set in the planet's rock as vanilla's sit in basalt, glowing in the planet's colour. |
| `shallow(name, liquid, floor, vanilla)` | A shallow blend of a liquid over a floor; the game draws its sprites from the two. |
| `wall(name, vanilla)` | A cliff wall with two variants and a large 2x2 sprite, with the vanilla wall's attributes and drops. |

From `TidePlanet`:

```java
tideReefSand = like(new Floor("tide-reef-sand"), Blocks.sand);
tideCoral = like(new Floor("tide-coral"), Blocks.moss);
tideLagoon = like(new Floor("tide-lagoon", 0), Blocks.water);
tideReefWater = shallow("tide-reef-water", tideLagoon, tideReefSand, Blocks.sandWater);
```

Edges between floors and the shallow-water blends are generated by the game.

## Floors that move

A `LivingFloor` gives off particles now and then: bubbles from the deep ocean, spores from brood moss, embers from
scorched rock. Floors can't animate their texture, so this is their moving part.

| Field | Meaning |
|---|---|
| `effect`, `effectColor` | What it gives off, and in which colour |
| `effectSpacing` | Average ticks between two effects of one emitting tile (90) |
| `every` | Only one tile in this many emits (8), picked by position so it stays put |

Tiles with a building on them stay quiet, and the Planet terrain particles setting turns the effects off.

## The generator

`planet(name, generator, atmosphereTint, iconTint, cloudTint, orbit)` makes the planet with a
`FactionPlanetGenerator(heightScl, waterOffset, seaSpawn, swap)`:

| Argument | Meaning |
|---|---|
| `heightScl`, `waterOffset` | Sea level. Serpulo's terrain height is `(pow(noise * heightScl, 2.3) + waterOffset) / (1 + waterOffset)` and the lowest heights are water. Serpulo uses 1.01 and 0.04; lower values make an ocean world. |
| `seaSpawn` | Adds an enemy spawn point on the deep-water tile farthest from the player's core, for the Tide's submarines. |
| `swap` | The table from every Serpulo terrain block to the planet's own. |

The swap table, shortened from `TidePlanet`:

```java
tide = planet("tide", new FactionPlanetGenerator(0.87f, -0.02f, true, ObjectMap.of(
        Blocks.deepwater, tideAbyss, Blocks.water, tideLagoon,
        Blocks.sand, tideReefSand, Blocks.darksand, tideBlackSand,
        Blocks.moss, tideCoral, Blocks.stone, tideBarnacleRock,
        Blocks.pine, tidePalm, Blocks.boulder, tideShell,
        ...
    )),
    Color.valueOf("2f6fd8"), Color.valueOf("5a8fd8"), Color.valueOf("d8eeff"), 52f);
```

> [!IMPORTANT]
> A Serpulo block missing from the swap table appears as itself, on the planet's surface and in its colours from space.
> Swap every floor, wall, tree, boulder and vent the Serpulo generator places.

`FactionPlanetGenerator` extends `EclipseSerpuloGenerator`, so ECLIPSE ores form on these planets as on Serpulo.

## Menus

`menu(m)` places the planet's terrain in the map editor, after the previous planet's:

```java
m.after(Blocks.whiteTreeDead, tideReefSand, tideBlackSand, tideCoral, ...);
```

The planets load in folder order (hive, ironhold, tide). `EclipseTechTree.load()` ends by adding the ECLIPSE planets
to the Serpulo tree, so their sectors show up in research.

## Serpulo

`EclipseSerpuloGenerator` replaces Serpulo's generator: vanilla generation, then a pass that places ECLIPSE ores on new
sectors, on bare ground without a vanilla ore. Rarer metals need more distance from the core and form smaller veins.

Premade maps in custom games get ECLIPSE ores when they load (`addToCustomMap()`), if they have vanilla ores and no
ECLIPSE ores yet. On a map with cores of several teams, rarity follows the distance to the nearest core of any team,
and on a mirror-symmetric map the veins are mirrored, so both sides get the same ore.

> [!WARNING]
> Each ore's noise is seeded by its name, and the ECLIPSE 1.0 ores keep the seeds they first had
> (`EclipseSerpuloGenerator.firstSlots`). Never rename an ore or change `firstSlots`, or the ore layout of every
> existing map changes.

## Erekir

`ErekirSupport` makes ECLIPSE playable on Erekir:

| Part | What ECLIPSE does |
|---|---|
| **Research** | ECLIPSE and the Serpulo basics it builds on are in Serpulo's tree, which is now also shown on Erekir. Research is shared, and Erekir's research screen can switch to that tree. |
| **Ores** | Erekir has no copper, lead, titanium, coal or scrap and none of ECLIPSE's ores, and its sectors are mostly hand-made. The first time any Erekir map loads, those ores are scattered on open ground, rarer further from the core. The tag `eclipse-erekir-ores` makes it happen once per map, on the server or in single player. |
| **Waves** | The factions join Erekir's waves, three times as tough (see [Units and factions](units-and-factions.md#factionwaves)). |

---

<sub>[← Units and factions](units-and-factions.md) &nbsp;·&nbsp; [All pages](README.md) &nbsp;·&nbsp; [Upgrade modules →](upgrade-modules.md)</sub>
