---
title: Heat
icon: eclipse-industrial-heater
related: eclipse-industrial-heater, eclipse-electric-heater, eclipse-geothermal-heat-tap, eclipse-thermal-storage, eclipse-heat-exchanger
---
!warn A heater gives its full heat only when its whole side touches the machine|Heat is shared over the tiles in contact: a 2x2 heater hanging half off a 3x3 furnace gives half its heat. On a 3x3 machine, one 2x2 heater fits per side.

Many ECLIPSE machines need [accent]heat[], the same heat system as Serpulo's newer blocks. A machine shows its heat requirement in its stats; with less heat it runs slower or not at all. Universal machines with heat recipes (the Blast Furnace) stop completely below the heat a recipe needs.

[accent]Heat sources[] send heat out of the side they face, so point them at the machine:
- [accent]Industrial Heater[]: burns methane; its exhaust is flue gas.
- [accent]Electric Heater[]: turns power into heat, no fuel.
- [accent]Geothermal Heat Tap[]: free heat, but only on hot rock or magma rock.
- [accent]Fission Reactor[]: an enormous amount of heat for boilers.

[accent]Moving heat:[] the [accent]Heat Exchanger[] collects heat from its back and sides and passes it out of the front, so one heater can serve a machine around a corner. Some reactions give off waste heat you can recover this way. [accent]Thermal Storage[] works like an exchanger with a reservoir: it keeps heating for a while when the fuel runs out.

[accent]Heat into power:[] an [accent]Industrial Boiler[] makes steam from purified water using heat, and [accent]Steam Turbines[] turn the steam into power and return most of the water.

[accent]Placing a heater:[] the block in front of it is outlined, with how much heat it would get and what it needs.
