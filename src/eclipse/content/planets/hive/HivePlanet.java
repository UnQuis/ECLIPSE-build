package eclipse.content.planets.hive;

import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.struct.*;
import eclipse.content.planets.*;
import eclipse.content.planets.tide.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.entities.*;
import mindustry.graphics.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.environment.*;

import static eclipse.content.planets.PlanetParts.*;

/**
 * Hive: a spore jungle, the Swarm's world (setup/FactionWaves sends only it here). Its terrain takes the place of every
 * Serpulo floor, wall, tree and boulder the generator places (the swap table) and plays like the block it replaces.
 */
public class HivePlanet extends ContentFamily{
    public static Planet hive;
    public static Floor hiveCreep, hiveBroodMoss, hiveSporeSand, hiveChitin, hiveBile, hiveBileShallows;
    public static Block hiveFleshWall, hiveChitinWall, hiveStalk, hivePod;
    public static Floor hiveResin, hiveFeverFlesh, hiveHeart, hiveOvergrownPlating, hiveOvergrownPanel;
    public static Block hiveEngulfedWall;

    /** A puff of spores drifting up out of a pod. */
    public static final Effect sporePuff = new Effect(150f, e -> {
        Draw.color(e.color, 0.8f * e.fslope());
        Angles.randLenVectors(e.id, 3, 2f + e.fin() * 8f, (x, y) -> Fill.circle(e.x + x, e.y + y + e.fin() * 6f, 0.4f + e.fslope() * 0.8f));
    }).layer(Layer.debris);

    public HivePlanet(){
        text("hive", "Hive",
            "A spore-choked jungle world, the Swarm's home. It attacks every wave, breeders and Behemoths sooner than anywhere else. Research is shared with Serpulo.", "");
        text("hive-creep", "Creep", "", "");
        text("hive-brood-moss", "Brood Moss", "", "");
        text("hive-spore-sand", "Spore Sand", "", "");
        text("hive-chitin", "Chitin Scree", "", "");
        text("hive-bile", "Bile", "", "");
        text("hive-bile-shallows", "Bile Shallows", "", "");
        text("hive-flesh-wall", "Hive Resin", "", "");
        text("hive-chitin-wall", "Carapace Ridge", "", "");
        text("hive-stalk", "Fungal Stalk", "", "");
        text("hive-pod", "Egg Pod", "", "");
        text("hive-resin", "Resin Pool", "", "");
        text("hive-fever-flesh", "Fevered Flesh", "", "");
        text("hive-heart", "Burning Heart", "", "");
        text("hive-overgrown-plating", "Overgrown Plating", "", "");
        text("hive-overgrown-panel", "Overgrown Panel", "", "");
        text("hive-engulfed-wall", "Engulfed Wreck", "", "");
    }

    @Override
    public void create(){
        hiveCreep = like(new Floor("hive-creep"), Blocks.moss);
        hiveBroodMoss = like(new LivingFloor("hive-brood-moss"){{
            effect = sporePuff;
            effectColor = Color.valueOf("d996f0");
            effectSpacing = 160f;
            every = 5;
        }}, Blocks.sporeMoss);
        hiveSporeSand = like(new Floor("hive-spore-sand"), Blocks.sand);
        hiveChitin = like(new Floor("hive-chitin"), Blocks.shale);
        hiveBile = like(new Floor("hive-bile", 0), Blocks.taintedWater);
        hiveBileShallows = shallow("hive-bile-shallows", hiveBile, hiveSporeSand, Blocks.darksandTaintedWater);

        hiveFleshWall = wall("hive-flesh-wall", Blocks.sporeWall);
        hiveChitinWall = wall("hive-chitin-wall", Blocks.shaleWall);
        hiveStalk = new StaticTree("hive-stalk"){{ variants = 0; }};
        hivePod = new Prop("hive-pod"){{ variants = 2; }};

        //Serpulo's tar, hot rock, magma rock and enemy-base metal floors, in this planet's own look
        hiveResin = like(new Floor("hive-resin", 0), Blocks.tar);
        hiveFeverFlesh = heat(like(new Floor("hive-fever-flesh"), Blocks.hotrock), hiveCreep, "ff6a6a");
        hiveHeart = heat(like(new LivingFloor("hive-heart"){{
            effect = sporePuff;
            effectColor = Color.valueOf("ff9a80");
            effectSpacing = 120f;
            every = 2;
        }}, Blocks.magmarock), hiveCreep, "ff6a6a");
        hiveOvergrownPlating = like(new Floor("hive-overgrown-plating"), Blocks.metalFloor);
        hiveOvergrownPanel = like(new Floor("hive-overgrown-panel"), Blocks.darkPanel3);
        hiveEngulfedWall = wall("hive-engulfed-wall", Blocks.darkMetal);

        //what the map editor and generators put with each floor
        for(Floor f : new Floor[]{hiveCreep, hiveBroodMoss, hiveSporeSand, hiveBile, hiveBileShallows}) f.wall = hiveFleshWall;
        hiveChitin.wall = hiveChitinWall;
        for(Floor f : new Floor[]{hiveResin, hiveFeverFlesh, hiveHeart}) f.wall = hiveFleshWall;
        for(Floor f : new Floor[]{hiveOvergrownPlating, hiveOvergrownPanel}) f.wall = hiveEngulfedWall;
        for(Floor f : new Floor[]{hiveCreep, hiveBroodMoss, hiveSporeSand, hiveChitin}) f.decoration = hivePod;

        hive = planet("hive", new FactionPlanetGenerator(1.01f, 0.04f, false, ObjectMap.of(
                //no deep water: its spawn points can end up at sea, and the Swarm walks
                Blocks.deepwater, hiveBileShallows, Blocks.deepTaintedWater, hiveBileShallows, Blocks.water, hiveBileShallows, Blocks.taintedWater, hiveBileShallows,
                Blocks.sandWater, hiveBileShallows, Blocks.darksandWater, hiveBileShallows, Blocks.darksandTaintedWater, hiveBileShallows,
                Blocks.moss, hiveCreep, Blocks.grass, hiveCreep, Blocks.sporeMoss, hiveBroodMoss,
                Blocks.sand, hiveSporeSand, Blocks.darksand, hiveSporeSand, Blocks.dirt, hiveSporeSand, Blocks.mud, hiveSporeSand,
                Blocks.salt, hiveSporeSand, Blocks.charr, hiveSporeSand,
                Blocks.shale, hiveChitin, Blocks.stone, hiveChitin, Blocks.basalt, hiveChitin, Blocks.dacite, hiveChitin, Blocks.craters, hiveChitin,
                Blocks.snow, hiveChitin, Blocks.ice, hiveChitin, Blocks.iceSnow, hiveChitin,
                Blocks.sporeWall, hiveFleshWall, Blocks.stoneWall, hiveFleshWall, Blocks.sandWall, hiveFleshWall, Blocks.saltWall, hiveFleshWall,
                Blocks.snowWall, hiveFleshWall, Blocks.iceWall, hiveFleshWall, Blocks.dirtWall, hiveFleshWall,
                Blocks.duneWall, hiveChitinWall, Blocks.shaleWall, hiveChitinWall, Blocks.daciteWall, hiveChitinWall,
                Blocks.sporePine, hiveStalk, Blocks.pine, hiveStalk, Blocks.snowPine, hiveStalk, Blocks.whiteTree, hiveStalk,
                Blocks.whiteTreeDead, hiveStalk, Blocks.shrubs, hiveStalk,
                Blocks.boulder, hivePod, Blocks.sandBoulder, hivePod, Blocks.snowBoulder, hivePod, Blocks.basaltBoulder, hivePod,
                Blocks.shaleBoulder, hivePod, Blocks.daciteBoulder, hivePod, Blocks.sporeCluster, hivePod,
                Blocks.tar, hiveResin, Blocks.hotrock, hiveFeverFlesh, Blocks.magmarock, hiveHeart,
                Blocks.metalFloor, hiveOvergrownPlating, Blocks.metalFloorDamaged, hiveOvergrownPlating,
                Blocks.darkPanel3, hiveOvergrownPanel, Blocks.darkPanel4, hiveOvergrownPanel, Blocks.darkPanel6, hiveOvergrownPanel, Blocks.darkMetal, hiveEngulfedWall
            )),
            Color.valueOf("8a4fc0"), Color.valueOf("b37aff"), Color.valueOf("d9c2f0"), 66f);
    }

    @Override
    public void menu(Menu m){
        m.after(TidePlanet.tideWreckWall, hiveCreep, hiveBroodMoss, hiveSporeSand, hiveChitin, hiveBile, hiveBileShallows,
            hiveFleshWall, hiveChitinWall, hiveStalk, hivePod,
            hiveResin, hiveFeverFlesh, hiveHeart, hiveOvergrownPlating, hiveOvergrownPanel, hiveEngulfedWall);
    }
}
