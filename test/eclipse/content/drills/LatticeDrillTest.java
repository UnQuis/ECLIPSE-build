package eclipse.content.drills;

import arc.math.geom.*;
import arc.struct.*;
import eclipse.content.drills.latticedrill.*;
import eclipse.content.drills.latticedrill.LatticeDrill.*;
import eclipse.content.materials.bromine.*;
import eclipse.test.*;
import mindustry.content.*;
import mindustry.world.*;
import org.junit.jupiter.api.*;

import static eclipse.content.materials.copper.Copper.*;
import static eclipse.test.TestGame.*;
import static mindustry.Vars.*;
import static org.junit.jupiter.api.Assertions.*;

/** The Lattice Drill mines a whole connected ore patch, shared between drills without overlap. */
class LatticeDrillTest{

    @BeforeAll
    static void boot(){
        TestGame.boot();
    }

    /**
     * Patch A: 12x10 copper with a lead strip touching it and a wall inside; patch B: separate copper 8 tiles away. Two
     * drills at the edges of patch A, powered from off the ore, the first emptying into a container.
     */
    static LatticeBuild[] twoDrillsOnOnePatch(){
        world(80, 60);
        for(int x = 20; x < 32; x++) for(int y = 20; y < 30; y++) world.tile(x, y).setOverlay(Blocks.oreCopper);
        for(int x = 20; x < 32; x++) for(int y = 30; y < 32; y++) world.tile(x, y).setOverlay(Blocks.oreLead);
        for(int x = 40; x < 45; x++) for(int y = 20; y < 25; y++) world.tile(x, y).setOverlay(Blocks.oreCopper);
        LatticeBuild a = (LatticeBuild)place(LatticeDrillDefinition.latticeDrill, 21, 21), b = (LatticeBuild)place(LatticeDrillDefinition.latticeDrill, 30, 28);
        place(Blocks.powerSource, 19, 21);
        place(Blocks.powerSource, 32, 28);
        place(Blocks.copperWall, 25, 25);
        place(Blocks.container, 21, 18);
        return new LatticeBuild[]{a, b};
    }

    @Test
    void twoDrillsShareTheirPatchWithoutOverlapAndMine(){
        LatticeBuild[] drills = twoDrillsOnOnePatch();
        step(60 * 45);
        IntSet union = new IntSet();
        int overlap = 0, outside = 0;
        for(LatticeBuild d : drills){
            for(int i = 0; i < d.covered.size; i++){
                int pos = d.covered.get(i);
                if(!union.add(pos)) overlap++;
                Tile t = world.tile(pos);
                if(t.overlay() != Blocks.oreCopper || t.x >= 32) outside++;
            }
        }
        assertEquals(0, overlap, "tiles claimed by both drills");
        assertEquals(0, outside, "tiles outside the copper patch");
        assertEquals(119, union.size, "free patch tiles covered (120 minus the wall)");
        assertTrue(world.build(21, 18).items.get(chalcocite) > 0, "nothing delivered");
    }

    @Test
    void aDrillGivesUpATileSomethingIsBuiltOn(){
        LatticeBuild a = twoDrillsOnOnePatch()[0];
        step(60 * 45);
        int pos = a.covered.peek();
        place(Blocks.copperWall, Point2.x(pos), Point2.y(pos));
        step(120);
        assertFalse(a.covered.contains(pos), "the built-on tile is still covered");
    }

    @Test
    void coolantAndDrillingFluidSpeedItUp(){
        LatticeBuild a = twoDrillsOnOnePatch()[0];
        step(60 * 45);
        float perTile = a.rate() / a.covered.size;
        liquidSource(21, 19, Liquids.cryofluid);
        step(120);
        LatticeDrill type = (LatticeDrill)a.block;
        assertEquals(type.boostFor(Liquids.cryofluid), a.rate() / a.covered.size / perTile, 0.05f, "speed-up with cryofluid");
        //bromine drilling fluid boosts 3x, more than cryofluid; turrets don't take it as coolant
        assertTrue(type.takes(Bromine.drillingFluid), "the Lattice Drill refuses drilling fluid");
        assertEquals(3f, type.boostFor(Bromine.drillingFluid), "drilling fluid's boost");
        assertTrue(type.boostFor(Liquids.cryofluid) < 3f, "cryofluid boosts as much as drilling fluid");
        assertFalse(Bromine.drillingFluid.coolant, "turrets would take drilling fluid as coolant");
    }
}
