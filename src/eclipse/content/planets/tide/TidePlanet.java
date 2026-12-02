package eclipse.content.planets.tide;

import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.struct.*;
import eclipse.content.planets.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.entities.*;
import mindustry.graphics.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.environment.*;

import static eclipse.content.planets.PlanetParts.*;

/**
 * Tide: an ocean world of islands, held by the Tide (setup/FactionWaves sends only it here), with a spawn point at sea
 * for its submarines. Its terrain takes the place of every Serpulo floor, wall, tree and boulder the generator places
 * (the swap table) and plays like the block it replaces.
 */
public class TidePlanet extends ContentFamily{
    public static Planet tide;
    public static Floor tideReefSand, tideBlackSand, tideCoral, tideBarnacleRock, tideLagoon, tideAbyss, tideReefWater, tideBlackSandWater;
    public static Block tideSandstoneWall, tideBasaltWall, tideCoralWall, tidePalm, tideShell;
    public static Floor tideOilSeep, tideVentRock, tideVent, tideSunkenPlating, tideSunkenPanel;
    public static Block tideWreckWall;

    /** Bubbles rising from the deep and popping. */
    public static final Effect bubble = new Effect(70f, e -> {
        Draw.color(e.color, 0.55f * e.fout());
        Lines.stroke(0.6f);
        Lines.circle(e.x + Mathf.sin(e.time * 0.12f + e.id) * 1f, e.y + e.fin() * 5f, 0.6f + e.fin() * 1.2f);
    }).layer(Layer.debris);

    public TidePlanet(){
        text("tide", "Tide",
            "An ocean world of scattered islands, held by the Tide. Its boats attack every wave and its submarines come from the open sea; ground armies drown here. Research is shared with Serpulo.", "");
        text("tide-reef-sand", "Reef Sand", "", "");
        text("tide-black-sand", "Black Sand", "", "");
        text("tide-coral", "Coral Bed", "", "");
        text("tide-barnacle-rock", "Barnacle Rock", "", "");
        text("tide-lagoon", "Lagoon Water", "", "");
        text("tide-abyss", "Abyssal Water", "", "");
        text("tide-reef-water", "Shallow Reef Water", "", "");
        text("tide-black-sand-water", "Shallow Black Sand Water", "", "");
        text("tide-sandstone-wall", "Sandstone Cliff", "", "");
        text("tide-basalt-wall", "Basalt Columns", "", "");
        text("tide-coral-wall", "Coral Reef", "", "");
        text("tide-palm", "Palm", "", "");
        text("tide-shell", "Sea Shell", "", "");
        text("tide-oil-seep", "Oil Seep", "", "");
        text("tide-vent-rock", "Vent Rock", "", "");
        text("tide-vent", "Black Smoker", "", "");
        text("tide-sunken-plating", "Sunken Hull Plating", "", "");
        text("tide-sunken-panel", "Sunken Hull Panel", "", "");
        text("tide-wreck-wall", "Hull Wreckage", "", "");
    }

    @Override
    public void create(){
        tideReefSand = like(new Floor("tide-reef-sand"), Blocks.sand);
        tideBlackSand = like(new Floor("tide-black-sand"), Blocks.darksand);
        tideCoral = like(new Floor("tide-coral"), Blocks.moss);
        tideBarnacleRock = like(new Floor("tide-barnacle-rock"), Blocks.stone);
        tideLagoon = like(new Floor("tide-lagoon", 0), Blocks.water);
        tideAbyss = like(new LivingFloor("tide-abyss", 0){{
            effect = bubble;
            effectColor = Color.valueOf("bfe4ff");
            effectSpacing = 110f;
        }}, Blocks.deepwater);
        tideReefWater = shallow("tide-reef-water", tideLagoon, tideReefSand, Blocks.sandWater);
        tideBlackSandWater = shallow("tide-black-sand-water", tideLagoon, tideBlackSand, Blocks.darksandWater);

        tideSandstoneWall = wall("tide-sandstone-wall", Blocks.sandWall);
        tideBasaltWall = wall("tide-basalt-wall", Blocks.duneWall);
        tideCoralWall = wall("tide-coral-wall", Blocks.sporeWall);
        tidePalm = new StaticTree("tide-palm"){{ variants = 0; }};
        tideShell = new Prop("tide-shell"){{ variants = 2; }};

        //Serpulo's tar, hot rock, magma rock and enemy-base metal floors, in this planet's own look
        tideOilSeep = like(new Floor("tide-oil-seep", 0), Blocks.tar);
        tideVentRock = heat(like(new Floor("tide-vent-rock"), Blocks.hotrock), tideBarnacleRock, "f08a3c");
        tideVent = heat(like(new LivingFloor("tide-vent"){{
            effect = bubble;
            effectColor = Color.valueOf("ffd8a0");
            effectSpacing = 60f;
            every = 1;
        }}, Blocks.magmarock), tideBarnacleRock, "f08a3c");
        tideSunkenPlating = like(new Floor("tide-sunken-plating"), Blocks.metalFloor);
        tideSunkenPanel = like(new Floor("tide-sunken-panel"), Blocks.darkPanel3);
        tideWreckWall = wall("tide-wreck-wall", Blocks.darkMetal);

        //what the map editor and generators put with each floor
        for(Floor f : new Floor[]{tideReefSand, tideReefWater, tideLagoon, tideAbyss}) f.wall = tideSandstoneWall;
        for(Floor f : new Floor[]{tideBlackSand, tideBlackSandWater, tideBarnacleRock}) f.wall = tideBasaltWall;
        tideCoral.wall = tideCoralWall;
        for(Floor f : new Floor[]{tideOilSeep, tideVentRock, tideVent}) f.wall = tideBasaltWall;
        for(Floor f : new Floor[]{tideSunkenPlating, tideSunkenPanel}) f.wall = tideWreckWall;
        for(Floor f : new Floor[]{tideReefSand, tideBlackSand, tideCoral, tideBarnacleRock}) f.decoration = tideShell;

        tide = planet("tide", new FactionPlanetGenerator(0.87f, -0.02f, true, ObjectMap.of(
                Blocks.deepwater, tideAbyss, Blocks.deepTaintedWater, tideAbyss, Blocks.water, tideLagoon, Blocks.taintedWater, tideLagoon,
                Blocks.sandWater, tideReefWater, Blocks.darksandWater, tideBlackSandWater, Blocks.darksandTaintedWater, tideBlackSandWater,
                Blocks.sand, tideReefSand, Blocks.darksand, tideBlackSand, Blocks.dirt, tideBlackSand, Blocks.mud, tideBlackSand, Blocks.charr, tideBlackSand,
                Blocks.moss, tideCoral, Blocks.sporeMoss, tideCoral, Blocks.grass, tideCoral,
                Blocks.stone, tideBarnacleRock, Blocks.basalt, tideBarnacleRock, Blocks.shale, tideBarnacleRock, Blocks.dacite, tideBarnacleRock, Blocks.craters, tideBarnacleRock,
                Blocks.salt, tideBarnacleRock, Blocks.snow, tideBarnacleRock, Blocks.ice, tideBarnacleRock, Blocks.iceSnow, tideBarnacleRock,
                Blocks.sandWall, tideSandstoneWall, Blocks.saltWall, tideSandstoneWall, Blocks.snowWall, tideSandstoneWall, Blocks.iceWall, tideSandstoneWall,
                Blocks.daciteWall, tideSandstoneWall, Blocks.dirtWall, tideSandstoneWall,
                Blocks.duneWall, tideBasaltWall, Blocks.stoneWall, tideBasaltWall, Blocks.shaleWall, tideBasaltWall,
                Blocks.sporeWall, tideCoralWall,
                Blocks.sporePine, tidePalm, Blocks.pine, tidePalm, Blocks.snowPine, tidePalm, Blocks.whiteTree, tidePalm, Blocks.whiteTreeDead, tidePalm, Blocks.shrubs, tidePalm,
                Blocks.boulder, tideShell, Blocks.sandBoulder, tideShell, Blocks.snowBoulder, tideShell, Blocks.basaltBoulder, tideShell,
                Blocks.shaleBoulder, tideShell, Blocks.daciteBoulder, tideShell, Blocks.sporeCluster, tideShell,
                Blocks.tar, tideOilSeep, Blocks.hotrock, tideVentRock, Blocks.magmarock, tideVent,
                Blocks.metalFloor, tideSunkenPlating, Blocks.metalFloorDamaged, tideSunkenPlating,
                Blocks.darkPanel3, tideSunkenPanel, Blocks.darkPanel4, tideSunkenPanel, Blocks.darkPanel6, tideSunkenPanel, Blocks.darkMetal, tideWreckWall
            )),
            Color.valueOf("2f6fd8"), Color.valueOf("5a8fd8"), Color.valueOf("d8eeff"), 52f);
    }

    @Override
    public void menu(Menu m){
        //the planets' terrain comes after Serpulo's, one group per planet
        m.after(Blocks.whiteTreeDead, tideReefSand, tideBlackSand, tideCoral, tideBarnacleRock, tideLagoon, tideAbyss,
            tideReefWater, tideBlackSandWater, tideSandstoneWall, tideBasaltWall, tideCoralWall, tidePalm, tideShell,
            tideOilSeep, tideVentRock, tideVent, tideSunkenPlating, tideSunkenPanel, tideWreckWall);
    }
}
