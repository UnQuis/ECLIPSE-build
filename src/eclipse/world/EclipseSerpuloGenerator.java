package eclipse.world;

import arc.math.*;
import arc.struct.*;
import arc.util.*;
import arc.util.noise.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.game.*;
import mindustry.maps.planet.*;
import mindustry.world.*;
import mindustry.world.blocks.storage.CoreBlock.*;

import static mindustry.Vars.*;

/** Vanilla Serpulo generation, plus an extra pass that places ECLIPSE ores on newly generated sectors. */
public class EclipseSerpuloGenerator extends SerpuloPlanetGenerator{

    @Override
    protected void generate(){
        super.generate();
        addOres(tiles, seed + sector.id);
    }

    /**
     * Custom games: premade Serpulo maps have fixed ores, so ECLIPSE ores are added when such a map loads.
     * Only maps that have vanilla ores and no ECLIPSE ores yet: real playable maps, not test or editor worlds,
     * and a save that already got them is left alone. Campaign sectors use the generator instead.
     */
    public static void addToCustomMap(){
        if(net.client() || state.rules.sector != null || state.rules.editor || state.rules.planet != Planets.serpulo) return;
        Seq<Block> eclipse = eclipseOres().map(v -> v.ore), base = baseOres().map(v -> v.ore);
        boolean vanillaOre = false;
        int seed = world.width() * 7919 + world.height(); //state.map is not set yet; derive a per-map seed from its layout
        for(Tile t : world.tiles){
            Block o = t.overlay();
            seed = seed * 31 + o.id;
            if(eclipse.contains(o)) return;
            if(base.contains(o)) vanillaOre = true;
        }
        if(vanillaOre) addOres(world.tiles, seed, true);
    }

    /**
     * Scatters ECLIPSE ore veins on bare ground that has no vanilla ore.
     * Rarer metals need more distance from the player's core and appear in smaller veins.
     */
    public static void addOres(Tiles tiles, int seed){
        addOres(tiles, seed, false);
    }

    /**
     * As {@link #addOres(Tiles, int)}; with fair on, a map with cores of two or more teams (one the game lets you play as
     * PvP) is treated fairly: rarity grows with the distance to the nearest core of any team, so every base gets the same
     * rings, and on a mirror-symmetric map the veins are mirrored too, so both sides get the same ore.
     */
    public static void addOres(Tiles tiles, int seed, boolean fair){
        addOres(tiles, seed, fair, eclipseOres());
    }

    /** One row of an ore table: the ore, its noise scale, its threshold near the core and at the far edge, and its minimum distance (0-1 of the map). */
    public static class OreVein{
        public final Block ore;
        public final float scale, near, far, minDst;

        public OreVein(Block ore, float scale, float near, float far, float minDst){
            this.ore = ore;
            this.scale = scale;
            this.near = near;
            this.far = far;
            this.minDst = minDst;
        }
    }

    /** ECLIPSE's ores: the veins every material family declares (MaterialFamily.vein). */
    public static Seq<OreVein> eclipseOres(){
        Seq<OreVein> out = new Seq<>();
        for(MaterialFamily family : Definitions.materialFamilies) out.addAll(family.veins);
        //a tile goes to the first vein that claims it: the first ores keep their order, so maps keep their layout
        return out.sort(Structs.comps(Structs.comparingInt(v -> firstSlots.get(v.ore.name, Integer.MAX_VALUE)), Structs.comparing(v -> v.ore.name)));
    }

    /** The Serpulo base ores the ECLIPSE chains need. */
    public static Seq<OreVein> baseOres(){
        return Seq.with(
            new OreVein(Blocks.oreCopper, 28f, 0.81f, 0.78f, 0.00f),
            new OreVein(Blocks.oreLead, 28f, 0.82f, 0.79f, 0.00f),
            new OreVein(Blocks.oreCoal, 24f, 0.85f, 0.81f, 0.08f),
            new OreVein(Blocks.oreScrap, 22f, 0.87f, 0.83f, 0.05f),
            new OreVein(Blocks.oreTitanium, 24f, 0.86f, 0.81f, 0.15f),
            new OreVein(Blocks.oreThorium, 18f, 0.90f, 0.86f, 0.40f)
        );
    }

    /**
     * The ores of ECLIPSE 1.0 and the base ores, by their place in the tables they first had: they keep that noise seed,
     * so the ore layout of any map stays as it was. Every other ore is seeded by its name, so adding one moves no other.
     */
    static final ObjectIntMap<String> firstSlots = new ObjectIntMap<>();

    static{
        String[][] tables = {
            {"eclipse-ore-nickel", "eclipse-ore-chromium", "eclipse-ore-cobalt", "eclipse-ore-tungsten", "eclipse-ore-molybdenum",
                "eclipse-ore-platinum", "eclipse-ore-aetherite", "eclipse-ore-bauxite"},
            {"ore-copper", "ore-lead", "ore-coal", "ore-scrap", "ore-titanium", "ore-thorium"}
        };
        for(String[] table : tables) for(int i = 0; i < table.length; i++) firstSlots.put(table[i], i + 1);
    }

    static int seedOf(Block ore){
        int slot = firstSlots.get(ore.name, 0);
        return slot > 0 ? 9173 * slot : ore.name.hashCode();
    }

    /** As {@link #addOres(Tiles, int, boolean)}, with a table of ores. */
    public static void addOres(Tiles tiles, int seed, boolean fair, Seq<OreVein> ores){

        Tile core = null;
        Seq<Tile> cores = new Seq<>();
        ObjectSet<Team> teams = new ObjectSet<>();
        for(Tile t : tiles){
            if(t.build instanceof CoreBuild c && c.tile == t && c.team != Team.derelict){
                if(core == null) core = t;
                cores.add(t);
                teams.add(c.team);
            }
        }
        float cx = core == null ? tiles.width / 2f : core.x, cy = core == null ? tiles.height / 2f : core.y;
        float maxDst = Mathf.dst(tiles.width, tiles.height) / 2f;
        //fair: distance to the nearest core, scaled by the largest such distance on the map; noise read at a mirrored tile
        boolean several = fair && teams.size > 1;
        float[] nearest = null;
        int[] partner = null;
        if(several){
            nearest = new float[tiles.width * tiles.height];
            float far = 1f;
            for(Tile t : tiles){
                float d = Float.MAX_VALUE;
                for(Tile c : cores) d = Math.min(d, Mathf.dst(t.x, t.y, c.x, c.y));
                nearest[t.x + t.y * tiles.width] = d;
                far = Math.max(far, d);
            }
            maxDst = far;
            partner = mirror(tiles, cores);
        }

        for(int i = 0; i < ores.size; i++){
            OreVein vein = ores.get(i);
            int oreSeed = seed + seedOf(vein.ore);

            for(Tile t : tiles){
                if(t.block() != Blocks.air || t.overlay() != Blocks.air || !t.floor().hasSurface() || t.floor().isLiquid) continue;
                int ti = t.x + t.y * tiles.width;
                float dst = Mathf.clamp((several ? nearest[ti] : Mathf.dst(t.x, t.y, cx, cy)) / maxDst);
                if(dst < vein.minDst) continue;
                float threshold = Mathf.lerp(vein.near, vein.far, dst);
                //on a mirrored map both tiles of a pair read the noise at the same one of them
                Tile at = partner == null || partner[ti] >= ti ? t : tiles.get(partner[ti] % tiles.width, partner[ti] / tiles.width);
                if(Simplex.noise2d(oreSeed, 2, 0.5, 1f / vein.scale, at.x, at.y) > threshold){
                    t.setOverlay(vein.ore);
                }
            }
        }
    }

    /**
     * The map's mirror symmetry, if it has one: for each tile (by array index) the index of its mirror image, or null when
     * no mirroring (left-right, top-bottom, a half turn, or either diagonal on square maps) maps at least 95% of the
     * floors and walls onto equal ones and every core onto a core.
     */
    static int[] mirror(Tiles tiles, Seq<Tile> cores){
        int w = tiles.width, h = tiles.height, best = -1;
        float bestMatch = 0.95f;
        for(int k = 0; k < 5; k++){
            if(k >= 3 && w != h) break;
            int same = 0;
            for(Tile t : tiles){
                Tile m = tiles.get(mx(k, t.x, t.y, w, h), my(k, t.x, t.y, w, h));
                if(m.floor() == t.floor() && m.block() == t.block()) same++;
            }
            float match = same / (float)(w * h);
            if(match < bestMatch) continue;
            boolean coresMatch = true;
            for(Tile c : cores){
                int x = mx(k, c.x, c.y, w, h), y = my(k, c.x, c.y, w, h);
                if(!cores.contains(o -> Math.abs(o.x - x) <= 2 && Math.abs(o.y - y) <= 2)) coresMatch = false;
            }
            if(coresMatch){
                best = k;
                bestMatch = match;
            }
        }
        if(best < 0) return null;
        int[] out = new int[w * h];
        for(Tile t : tiles) out[t.x + t.y * w] = mx(best, t.x, t.y, w, h) + my(best, t.x, t.y, w, h) * w;
        return out;
    }

    /** Mirror k of (x, y): 0 left-right, 1 top-bottom, 2 half turn, 3 main diagonal, 4 other diagonal. */
    static int mx(int k, int x, int y, int w, int h){
        return k == 0 || k == 2 ? w - 1 - x : k == 1 ? x : k == 3 ? y : h - 1 - y;
    }

    static int my(int k, int x, int y, int w, int h){
        return k == 1 || k == 2 ? h - 1 - y : k == 0 ? y : k == 3 ? x : w - 1 - x;
    }
}
