package eclipse.content.planets.ironhold;

import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.struct.*;
import eclipse.content.planets.*;
import eclipse.content.planets.hive.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.entities.*;
import mindustry.graphics.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.environment.*;

import static eclipse.content.planets.PlanetParts.*;

/**
 * Ironhold: scorched industrial ground, the Dominion's world (setup/FactionWaves sends only it here). Its terrain takes
 * the place of every Serpulo floor, wall, tree and boulder the generator places (the swap table) and plays like the block
 * it replaces.
 */
public class IronholdPlanet extends ContentFamily{
    public static Planet ironhold;
    public static Floor ironholdAsh, ironholdScorchedRock, ironholdPlating, ironholdSludge, ironholdSludgeShallows;
    public static Block ironholdSlagWall, ironholdScrapWall, ironholdScrap;
    public static Floor ironholdTar, ironholdCinder, ironholdMagma, ironholdDarkPlating;
    public static Block ironholdBulwarkWall;

    static final Color emberSmoke = Color.valueOf("4a403c"), emberHot = Color.valueOf("ffc060");

    /** An ember swaying up out of a crack, cooling from yellow to red, and a wisp of smoke. */
    public static final Effect ember = new Effect(100f, e -> {
        Draw.color(emberSmoke, 0.25f * e.fslope());
        Fill.circle(e.x, e.y + e.fin() * 9f, 1f + e.fin() * 3f);
        Draw.color(emberHot, e.color, e.fin());
        Draw.alpha(e.fout());
        Fill.circle(e.x + Mathf.sin(e.time * 0.09f + e.id) * 1.5f, e.y + e.fin() * 13f, 0.3f + 0.6f * e.fout());
    }).layer(Layer.debris);

    /** A greasy bubble popping on sludge. */
    public static final Effect sludgePop = new Effect(45f, e -> {
        Draw.color(e.color, 0.6f * e.fout());
        Lines.stroke(0.5f);
        Lines.circle(e.x, e.y, 0.5f + e.fin() * 2.5f);
    }).layer(Layer.debris);

    public IronholdPlanet(){
        text("ironhold", "Ironhold",
            "A scorched industrial wasteland, the Dominion's stronghold. Its armoured tanks and gunships attack every wave, with both bosses sooner than anywhere else. Research is shared with Serpulo.", "");
        text("ironhold-ash", "Ash", "", "");
        text("ironhold-scorched-rock", "Scorched Rock", "", "");
        text("ironhold-plating", "Fortress Plating", "", "");
        text("ironhold-sludge", "Sludge", "", "");
        text("ironhold-sludge-shallows", "Sludge Shallows", "", "");
        text("ironhold-slag-wall", "Slag Cliff", "", "");
        text("ironhold-scrap-wall", "Wreckage Heap", "", "");
        text("ironhold-scrap", "Scrap Chunk", "", "");
        text("ironhold-tar", "Bitumen", "", "");
        text("ironhold-cinder", "Slag Crust", "", "");
        text("ironhold-magma", "Magma", "", "");
        text("ironhold-dark-plating", "Dark Fortress Plating", "", "");
        text("ironhold-bulwark-wall", "Bulwark Armour", "", "");
    }

    @Override
    public void create(){
        ironholdAsh = like(new Floor("ironhold-ash"), Blocks.darksand);
        ironholdScorchedRock = like(new LivingFloor("ironhold-scorched-rock"){{
            effect = ember;
            effectColor = Color.valueOf("c8401c");
            effectSpacing = 120f;
            every = 6;
        }}, Blocks.basalt);
        ironholdPlating = like(new Floor("ironhold-plating"), Blocks.metalFloor);
        ironholdSludge = like(new LivingFloor("ironhold-sludge", 0){{
            effect = sludgePop;
            effectColor = Color.valueOf("6a6050");
            effectSpacing = 140f;
        }}, Blocks.taintedWater);
        ironholdSludgeShallows = shallow("ironhold-sludge-shallows", ironholdSludge, ironholdAsh, Blocks.darksandTaintedWater);

        ironholdSlagWall = wall("ironhold-slag-wall", Blocks.duneWall);
        ironholdScrapWall = wall("ironhold-scrap-wall", Blocks.stoneWall);
        ironholdScrap = new Prop("ironhold-scrap"){{ variants = 2; }};

        //Serpulo's tar, hot rock, magma rock and enemy-base metal floors, in this planet's own look
        ironholdTar = like(new Floor("ironhold-tar", 0), Blocks.tar);
        ironholdCinder = heat(like(new Floor("ironhold-cinder"), Blocks.hotrock), ironholdScorchedRock, "f08a3c");
        ironholdMagma = heat(like(new LivingFloor("ironhold-magma"){{
            effect = ember;
            effectColor = Color.valueOf("c8401c");
            effectSpacing = 90f;
            every = 2;
        }}, Blocks.magmarock), ironholdScorchedRock, "ff8a30");
        ironholdDarkPlating = like(new Floor("ironhold-dark-plating"), Blocks.darkPanel3);
        ironholdBulwarkWall = wall("ironhold-bulwark-wall", Blocks.darkMetal);

        //what the map editor and generators put with each floor
        for(Floor f : new Floor[]{ironholdAsh, ironholdScorchedRock, ironholdSludge, ironholdSludgeShallows}) f.wall = ironholdSlagWall;
        ironholdPlating.wall = ironholdScrapWall;
        for(Floor f : new Floor[]{ironholdTar, ironholdCinder, ironholdMagma}) f.wall = ironholdSlagWall;
        ironholdDarkPlating.wall = ironholdBulwarkWall;
        for(Floor f : new Floor[]{ironholdAsh, ironholdScorchedRock, ironholdPlating}) f.decoration = ironholdScrap;

        ironhold = planet("ironhold", new FactionPlanetGenerator(1.01f, 0.06f, false, ObjectMap.of(
                //no deep water: its spawn points can end up at sea, and the Dominion's tanks drive
                Blocks.deepwater, ironholdSludge, Blocks.deepTaintedWater, ironholdSludge, Blocks.water, ironholdSludge, Blocks.taintedWater, ironholdSludge,
                Blocks.sandWater, ironholdSludgeShallows, Blocks.darksandWater, ironholdSludgeShallows, Blocks.darksandTaintedWater, ironholdSludgeShallows,
                Blocks.sand, ironholdAsh, Blocks.darksand, ironholdAsh, Blocks.dirt, ironholdAsh, Blocks.mud, ironholdAsh, Blocks.charr, ironholdAsh,
                Blocks.grass, ironholdAsh, Blocks.moss, ironholdAsh, Blocks.sporeMoss, ironholdAsh,
                Blocks.basalt, ironholdScorchedRock, Blocks.dacite, ironholdScorchedRock, Blocks.shale, ironholdScorchedRock, Blocks.craters, ironholdScorchedRock,
                Blocks.snow, ironholdScorchedRock, Blocks.ice, ironholdScorchedRock, Blocks.iceSnow, ironholdScorchedRock,
                Blocks.salt, ironholdPlating, Blocks.stone, ironholdPlating,
                Blocks.duneWall, ironholdSlagWall, Blocks.sandWall, ironholdSlagWall, Blocks.saltWall, ironholdSlagWall, Blocks.daciteWall,
                ironholdSlagWall, Blocks.dirtWall, ironholdSlagWall,
                Blocks.sporeWall, ironholdScrapWall, Blocks.shaleWall, ironholdScrapWall, Blocks.stoneWall, ironholdScrapWall,
                Blocks.snowWall, ironholdScrapWall, Blocks.iceWall, ironholdScrapWall,
                Blocks.sporePine, ironholdScrapWall, Blocks.pine, ironholdScrapWall, Blocks.snowPine, ironholdScrapWall, Blocks.whiteTree, ironholdScrapWall,
                Blocks.whiteTreeDead, ironholdScrapWall, Blocks.shrubs, ironholdScrapWall,
                Blocks.boulder, ironholdScrap, Blocks.sandBoulder, ironholdScrap, Blocks.snowBoulder, ironholdScrap, Blocks.basaltBoulder, ironholdScrap,
                Blocks.shaleBoulder, ironholdScrap, Blocks.daciteBoulder, ironholdScrap, Blocks.sporeCluster, ironholdScrap,
                Blocks.tar, ironholdTar, Blocks.hotrock, ironholdCinder, Blocks.magmarock, ironholdMagma,
                Blocks.metalFloor, ironholdPlating, Blocks.metalFloorDamaged, ironholdPlating,
                Blocks.darkPanel3, ironholdDarkPlating, Blocks.darkPanel4, ironholdDarkPlating, Blocks.darkPanel6, ironholdDarkPlating, Blocks.darkMetal, ironholdBulwarkWall
            )),
            Color.valueOf("c0603a"), Color.valueOf("e0683a"), Color.valueOf("8a8a92"), 80f);
    }

    @Override
    public void menu(Menu m){
        m.after(HivePlanet.hiveEngulfedWall, ironholdAsh, ironholdScorchedRock, ironholdPlating, ironholdSludge, ironholdSludgeShallows,
            ironholdSlagWall, ironholdScrapWall, ironholdScrap,
            ironholdTar, ironholdCinder, ironholdMagma, ironholdDarkPlating, ironholdBulwarkWall);
    }
}
