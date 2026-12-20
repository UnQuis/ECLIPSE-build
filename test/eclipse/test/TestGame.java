package eclipse.test;

import arc.*;
import arc.files.*;
import arc.graphics.*;
import arc.math.*;
import arc.mock.*;
import arc.util.*;
import arc.util.serialization.*;
import eclipse.*;
import eclipse.setup.*;
import mindustry.*;
import mindustry.content.*;
import mindustry.core.*;
import mindustry.game.*;
import mindustry.game.EventType.*;
import mindustry.gen.*;
import mindustry.io.*;
import mindustry.mod.*;
import mindustry.mod.Mods.*;
import mindustry.net.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.environment.*;
import mindustry.world.blocks.sandbox.ItemSource.*;
import mindustry.world.blocks.sandbox.LiquidSource.*;

import static mindustry.Vars.*;

/**
 * The real game, headless, with ECLIPSE loaded the way the game loads it. {@link #boot()} runs once per test run;
 * {@link #world(int, int)} gives each test a fresh flat world, so tests never see each other's buildings.
 */
public final class TestGame{
    private static boolean booted;

    private TestGame(){}

    /** Starts the game and loads ECLIPSE (and {@link DependentMod}). Safe to call from every test class. */
    public static synchronized void boot(){
        if(booted) return;
        booted = true;

        Fi data = Fi.tempDirectory("eclipse-test");
        Core.settings = new MockSettings();
        Core.settings.setDataDirectory(data);
        Core.settings.setJson(JsonIO.json); //as the client does; sector info is saved through it
        Core.files = new MockFiles();
        Core.app = new MockApplication();
        Core.graphics = new MockGraphics();
        Core.audio = new MockAudio(); //turrets play sounds when firing
        //the game's English texts with ECLIPSE's on top, as the game merges a mod's bundle (never the computer's language)
        Core.bundle = I18NBundle.createBundle(Core.files.internal("bundles/bundle"), java.util.Locale.ROOT);
        Core.bundle.getProperties().putAll(readProperties(new Fi("assets/bundles/bundle.properties")));
        Time.setDeltaProvider(() -> 1f);

        headless = true;
        net = new Net(null);
        tree = new FileTree();
        Vars.init();
        world = new World();
        content.createBaseContent();

        //ECLIPSE, with its assets folder as the mod's files (what the jar holds), so it finds its wiki and translations
        Fi root = new Fi("assets");
        ModMeta meta = JsonIO.json.fromJson(ModMeta.class, Jval.read(new Fi("mod.hjson").readString()).toString(Jval.Jformat.plain));
        LoadedMod eclipse = new LoadedMod(root, root, new EclipseMod(), TestGame.class.getClassLoader(), meta);
        mods.list().add(eclipse);
        content.setCurrentMod(eclipse);
        eclipse.main.loadContent();

        ModMeta dependentMeta = new ModMeta();
        dependentMeta.name = "dependent";
        content.setCurrentMod(new LoadedMod(data, data, new Mod(){}, TestGame.class.getClassLoader(), dependentMeta));
        DependentMod.load();
        content.setCurrentMod(null);
        Events.fire(new ModContentLoadEvent());

        logic = new Logic();
        content.init();
    }

    /**
     * A fresh flat stone world of the given size: no waves, playing, empty teams and units, and the same random seed
     * every time, so a test gives the same result whatever ran before it. The game never ends in it: without this, a
     * world with no core of the player's team would be game over from the first tick, and some blocks stop working then.
     * There is no core unless the test places one; place one when units must find the team (the game only indexes the
     * units of teams that have a core, and enemies only target such teams).
     */
    public static void world(int width, int height){
        boot();
        Groups.clear();
        state.rules = new Rules();
        state.rules.waves = false;
        state.rules.canGameOver = false;
        state.gameOver = false;
        state.teams = new Teams();
        world.loadGenerator(width, height, tiles -> tiles.each((x, y) -> tiles.set(x, y, new Tile(x, y, Blocks.stone, Blocks.air, Blocks.air))));
        state.set(GameState.State.playing);
        Mathf.rand.setSeed(1);
    }

    /** Places a block for the player's team (sharded), facing east; returns its building. */
    public static Building place(Block block, int x, int y){
        return place(block, x, y, 0);
    }

    /** Places a block for the player's team (sharded) with a rotation (0 east, 1 north, 2 west, 3 south). */
    public static Building place(Block block, int x, int y, int rotation){
        return place(block, x, y, rotation, Team.sharded);
    }

    public static Building place(Block block, int x, int y, int rotation, Team team){
        Tile tile = world.tile(x, y);
        tile.setBlock(block, team, rotation);
        return tile.build;
    }

    /** A sandbox item source giving this item. */
    public static Building itemSource(int x, int y, Item item){
        ItemSourceBuild source = (ItemSourceBuild)place(Blocks.itemSource, x, y);
        source.outputItem = item;
        return source;
    }

    /** A sandbox liquid source giving this liquid. */
    public static Building liquidSource(int x, int y, Liquid liquid){
        LiquidSourceBuild source = (LiquidSourceBuild)place(Blocks.liquidSource, x, y);
        source.source = liquid;
        return source;
    }

    /** Runs the game for this many ticks (60 a second). Each tick also advances the game clock, as in the game. */
    public static void step(int ticks){
        for(int i = 0; i < ticks; i++){
            logic.update();
        }
    }

    public static arc.struct.ObjectMap<String, String> readProperties(Fi file){
        arc.struct.ObjectMap<String, String> map = new arc.struct.ObjectMap<>();
        try(var reader = file.reader("UTF-8")){
            arc.util.io.PropertiesUtils.load(map, reader);
        }catch(java.io.IOException e){
            throw new RuntimeException(e);
        }
        return map;
    }

    /**
     * A stand-in for another mod built on ECLIPSE, loaded after ECLIPSE as a mod that depends on it is. It declares
     * minerals through ECLIPSE's public API and adds an ore that drops the bare metal, which ECLIPSE must turn into the
     * mineral (checked in MineralsTest).
     */
    public static final class DependentMod{
        public static Item zinc, zincblende, malachite;
        public static Block oreZinc;

        static void load(){
            zinc = new Item("zinc", Color.valueOf("a8b0b8")){{ hardness = 1; }};
            zincblende = new Item("zincblende", Color.valueOf("6a5a48")){{ hardness = 1; }};
            oreZinc = new OreBlock("ore-zinc", zinc);
            UnitTypes.mono.mineItems.add(zinc);
            Minerals.add(zincblende, zinc);
            //a second mineral for a metal ECLIPSE already refines
            malachite = new Item("malachite", Color.valueOf("2e8b57")){{ hardness = 1; }};
            Minerals.add(malachite, Items.copper);
        }
    }
}
