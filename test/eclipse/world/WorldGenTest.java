package eclipse.world;

import arc.files.*;
import arc.math.*;
import eclipse.content.machines.biomasscultivator.*;
import eclipse.content.machines.coolingtower.*;
import eclipse.content.machines.geothermalheattap.*;
import eclipse.test.*;
import mindustry.content.*;
import mindustry.game.*;
import mindustry.gen.*;
import mindustry.io.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.environment.*;
import mindustry.world.blocks.heat.HeatProducer.*;
import mindustry.world.blocks.production.AttributeCrafter.*;
import mindustry.world.meta.*;
import org.junit.jupiter.api.*;

import static eclipse.content.materials.aetherite.Aetherite.*;
import static eclipse.content.materials.aluminium.Aluminium.*;
import static eclipse.content.materials.chromium.Chromium.*;
import static eclipse.content.materials.cobalt.Cobalt.*;
import static eclipse.content.materials.molybdenum.Molybdenum.*;
import static eclipse.content.materials.nickel.Nickel.*;
import static eclipse.content.materials.platinum.Platinum.*;
import static eclipse.content.materials.tungsten.Tungsten.*;
import static eclipse.test.TestGame.*;
import static mindustry.Vars.*;
import static org.junit.jupiter.api.Assertions.*;

/** Where ECLIPSE's ores generate (flat maps, real Serpulo sectors, premade maps, PvP maps), and what the ground does to machines. */
class WorldGenTest{

    @BeforeAll
    static void boot(){
        TestGame.boot();
    }

    static int count(Block ore){
        int n = 0;
        for(Tile t : world.tiles) if(t.overlay() == ore) n++;
        return n;
    }

    @Test
    void oresAreSpreadByRarityAndTheRareOnesKeepAwayFromTheCore(){
        //common to rare: nickel, chromium, cobalt, tungsten; molybdenum mid-table; platinum the rarest
        world.loadGenerator(300, 300, tiles -> {
            tiles.each((x, y) -> tiles.set(x, y, new Tile(x, y, Blocks.stone, Blocks.air, Blocks.air)));
            tiles.get(150, 150).setBlock(Blocks.coreShard, Team.sharded, 0);
            EclipseSerpuloGenerator.addOres(tiles, 1234);
        });
        Block[] ores = {oreNickel, oreChromium, oreCobalt, oreTungsten, oreMolybdenum, orePlatinum, oreBauxite};
        int[] counts = new int[ores.length];
        for(int i = 0; i < ores.length; i++){
            counts[i] = count(ores[i]);
            Block ore = ores[i];
            int n = counts[i];
            assertTrue(n > 0, () -> "no " + ore.name);
            assertTrue(n <= 300 * 300 * 0.03f, () -> ore.name + " covers more than 3% of the map");
        }
        for(int i = 1; i < 4; i++){
            int k = i;
            assertTrue(counts[i] < counts[i - 1], () -> ores[k].name + " should be rarer than " + ores[k - 1].name);
        }
        for(int i = 0; i < 5; i++) assertTrue(counts[5] < counts[i], "platinum should be the rarest");
        float nearest = Float.MAX_VALUE;
        for(Tile t : world.tiles) if(t.overlay() == oreTungsten) nearest = Math.min(nearest, Mathf.dst(t.x, t.y, 150, 150));
        //at least 0.35 of half the map's diagonal from the core
        assertTrue(nearest >= 0.35f * Mathf.dst(300, 300) / 2f - 0.5f, "tungsten too close to the core");
    }

    @Test
    void aGeneratedSerpuloSectorGetsEclipseOres(){
        world(10, 10);
        Sector sector = Planets.serpulo.sectors.find(s -> s.preset == null && !s.hasBase() && s.id > 20);
        world.loadSector(sector);
        int sum = 0;
        for(Block ore : new Block[]{oreNickel, oreChromium, oreCobalt, oreTungsten, oreMolybdenum, orePlatinum, oreBauxite}) sum += count(ore);
        assertTrue(sum > 0, () -> "sector " + sector.id + " generated no ECLIPSE ores");
    }

    @Test
    void aPremadeMapGetsEclipseOresOnce() throws java.io.IOException{
        world(10, 10);
        Fi file = Fi.tempFile("veins");
        file.write(WorldGenTest.class.getClassLoader().getResourceAsStream("maps/default/veins.msav"), false);
        world.loadMap(MapIO.createMap(file, true));
        int first = count(oreNickel) + count(oreChromium) + count(oreTungsten);
        assertTrue(first > 0, "the premade map got no ECLIPSE ores");
        EclipseSerpuloGenerator.addToCustomMap();
        assertEquals(first, count(oreNickel) + count(oreChromium) + count(oreTungsten), "ores were added a second time");
    }

    @Test
    void aMirroredPvpMapGetsMirroredOresOnBothSides(){
        int w = 240, h = 120;
        world.loadGenerator(w, h, tiles -> {
            tiles.each((x, y) -> tiles.set(x, y, new Tile(x, y, (Math.min(x, w - 1 - x) + y * 3) % 17 == 0 ? Blocks.sand : Blocks.stone, Blocks.air, Blocks.air)));
            for(int y = 40; y < 80; y++){ //a mirrored ridge in the middle
                tiles.get(110, y).setBlock(Blocks.stoneWall);
                tiles.get(w - 1 - 110, y).setBlock(Blocks.stoneWall);
            }
            tiles.get(20, 60).setBlock(Blocks.coreShard, Team.sharded, 0);
            tiles.get(w - 1 - 20, 60).setBlock(Blocks.coreShard, Team.crux, 0);
            EclipseSerpuloGenerator.addOres(tiles, 4321, true);
        });
        int mismatched = 0;
        for(Tile t : world.tiles){
            Tile m = world.tile(w - 1 - t.x, t.y);
            if(t.overlay() != m.overlay() && t.block() == Blocks.air && m.block() == Blocks.air) mismatched++;
        }
        assertEquals(0, mismatched, "tiles that differ from their mirror image");
        for(Block ore : new Block[]{oreNickel, oreChromium, oreCobalt, oreTungsten, oreMolybdenum, orePlatinum, oreAetherite, oreBauxite}){
            int left = 0, right = 0;
            for(Tile t : world.tiles) if(t.overlay() == ore){ if(t.x < w / 2) left++; else right++; }
            int l = left, r = right;
            assertEquals(l, r, () -> ore.name + " differs between the sides");
            //aetherite, the rarest, may not appear on a map this size at all, but never on one side only
            if(ore != oreAetherite) assertTrue(l > 0, () -> "no " + ore.name + " on a 240x120 PvP map");
        }
    }

    @Test
    void onAnUnmirroredPvpMapTheRareOresKeepTheSameDistanceFromEveryCore(){
        world.loadGenerator(240, 120, tiles -> {
            tiles.each((x, y) -> tiles.set(x, y, new Tile(x, y, Blocks.stone, Blocks.air, Blocks.air)));
            tiles.get(30, 30).setBlock(Blocks.coreShard, Team.sharded, 0);
            tiles.get(200, 90).setBlock(Blocks.coreShard, Team.crux, 0);
            EclipseSerpuloGenerator.addOres(tiles, 99, true);
        });
        float nearA = Float.MAX_VALUE, nearB = Float.MAX_VALUE, maxNearest = 0f;
        for(Tile t : world.tiles){
            maxNearest = Math.max(maxNearest, Math.min(Mathf.dst(t.x, t.y, 30, 30), Mathf.dst(t.x, t.y, 200, 90)));
            if(t.overlay() != oreTungsten) continue;
            nearA = Math.min(nearA, Mathf.dst(t.x, t.y, 30, 30));
            nearB = Math.min(nearB, Mathf.dst(t.x, t.y, 200, 90));
        }
        //tungsten keeps 0.35 of the largest nearest-core distance from either core
        float limit = 0.35f * maxNearest - 1f;
        assertTrue(nearA < Float.MAX_VALUE, "no tungsten");
        assertTrue(nearA >= limit && nearB >= limit, "tungsten too close to a core");
    }

    @Test
    void theGroundChangesTheMachinesBuiltOnIt(){
        world(40, 20);
        //the geothermal tap needs hot ground and scales with it
        for(int dx = 0; dx < 2; dx++) for(int dy = 0; dy < 2; dy++) world.tile(5 + dx, 5 + dy).setFloor((Floor)Blocks.hotrock);
        Block tap = GeothermalHeatTap.geothermalHeatTap;
        assertFalse(tap.canPlaceOn(world.tile(15, 15), Team.sharded, 0), "the geothermal tap can be placed on stone");
        Building geo = place(tap, 5, 5);
        //the same cooling tower on stone and on ice; the biomass cultivator on spore moss
        for(int dx = -1; dx <= 1; dx++) for(int dy = -1; dy <= 1; dy++) world.tile(25 + dx, 5 + dy).setFloor((Floor)Blocks.ice);
        for(int dx = 0; dx < 2; dx++) for(int dy = 0; dy < 2; dy++) world.tile(32 + dx, 5 + dy).setFloor((Floor)Blocks.sporeMoss);
        Building onStone = place(CoolingTower.coolingTower, 18, 5), onIce = place(CoolingTower.coolingTower, 25, 5), onMoss = place(BiomassCultivator.biomassCultivator, 32, 5);
        step(60 * 5);
        assertEquals(((mindustry.world.blocks.heat.HeatProducer)tap).heatOutput * tap.sumAttribute(Attribute.heat, 5, 5), ((HeatProducerBuild)geo).heat, 0.1f, "geothermal heat");
        float stone = ((AttributeCrafterBuild)onStone).efficiencyMultiplier(), ice = ((AttributeCrafterBuild)onIce).efficiencyMultiplier();
        assertTrue(ice > stone + 0.1f, () -> "ice gave no cooling bonus: " + ice + " against " + stone + " on stone");
        assertTrue(((AttributeCrafterBuild)onMoss).efficiencyMultiplier() > 1.05f, "spore moss gave no growth bonus");
    }
}
