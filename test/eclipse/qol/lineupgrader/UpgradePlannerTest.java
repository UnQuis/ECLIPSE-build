package eclipse.qol.lineupgrader;

import arc.struct.*;
import eclipse.content.transport.conveyors.*;
import eclipse.test.*;
import mindustry.content.*;
import mindustry.entities.units.*;
import mindustry.game.*;
import mindustry.gen.*;
import mindustry.world.*;
import org.junit.jupiter.api.*;

import static eclipse.test.TestGame.*;
import static mindustry.Vars.*;
import static org.junit.jupiter.api.Assertions.*;

/** Upgrade Section: which blocks one click covers, which upgrades are allowed, and the plans it queues. */
class UpgradePlannerTest{
    static Block ti, alu;
    static Building clicked, merging, wall, conduit;

    @BeforeAll
    static void boot(){
        TestGame.boot();
        ti = Blocks.titaniumConveyor;
        alu = Conveyors.aluminiumConveyor;
    }

    /** A titanium belt line with a corner, a gap, another type feeding it and a line merging into its side; walls; conduits. */
    @BeforeEach
    void layout(){
        world(40, 40);
        int x = 10, y = 10;
        for(int i = 0; i < 6; i++) place(ti, x + i, y, 0);
        for(int i = 0; i < 3; i++) place(ti, x + 6, y + i, 1);
        place(ti, x + 6, y + 4, 1); //after a gap: not part of the line
        place(ti, x + 6, y + 5, 1);
        place(Blocks.conveyor, x - 1, y, 0); //another type feeding the start
        for(int i = 3; i >= 1; i--) place(ti, x + 3, y - i, 1); //a line merging into the side
        clicked = world.build(x + 2, y);
        merging = world.build(x + 3, y - 2);
        //an L of 6 titanium walls; a copper wall touching it and a separate titanium wall aren't part of it
        for(int i = 0; i < 4; i++) place(Blocks.titaniumWall, x + i, y + 8);
        place(Blocks.titaniumWall, x, y + 9);
        place(Blocks.titaniumWall, x, y + 10);
        place(Blocks.copperWall, x + 4, y + 8);
        place(Blocks.titaniumWall, x + 6, y + 8);
        wall = world.build(x + 1, y + 8);
        for(int i = 0; i < 4; i++) place(Blocks.conduit, x + i, y + 14, 0);
        conduit = world.build(x + 1, y + 14);
    }

    @Test
    void oneClickCoversItsConnectedSectionOnly(){
        Seq<Building> line = UpgradePlanner.section(clicked, alu);
        assertEquals(9, line.size, "belts in the line (6 straight, the corner, 2 up)");
        assertFalse(line.contains(b -> b.tileY() < clicked.tileY()), "the line took the line merging into it");
        assertEquals(3, UpgradePlanner.section(merging, alu).size, "the merging line alone");
        assertEquals(6, UpgradePlanner.section(wall, Blocks.thoriumWall).size, "walls");
        assertEquals(4, UpgradePlanner.section(conduit, Blocks.platedConduit).size, "conduits");
    }

    @Test
    void onlyCompatibleUpgradesAreAllowed(){
        assertTrue(UpgradePlanner.canUpgrade(ti, alu), "titanium to aluminium conveyor refused");
        assertFalse(UpgradePlanner.canUpgrade(ti, ti), "the same block accepted");
        assertFalse(UpgradePlanner.canUpgrade(ti, Blocks.platedConduit), "conveyor to conduit accepted");
        assertFalse(UpgradePlanner.canUpgrade(Blocks.titaniumWall, Blocks.thoriumWallLarge), "small wall to large wall accepted");
        assertTrue(UpgradePlanner.section(clicked, Blocks.thoriumWall).isEmpty(), "a belt section for a wall");
    }

    @Test
    void itQueuesOnePlanPerBlockWithItsRotationAndNothingTwice(){
        Unit builder = UnitTypes.poly.create(Team.sharded);
        Seq<Building> line = UpgradePlanner.section(clicked, alu);
        assertEquals(9, UpgradePlanner.queue(builder, line, alu), "plans queued");
        assertEquals(0, UpgradePlanner.queue(builder, line, alu), "plans queued by a second click");
        Seq<BuildPlan> queued = new Seq<>();
        for(BuildPlan p : builder.plans) queued.add(p);
        assertTrue(line.allMatch(b -> queued.contains(p -> p.x == b.tileX() && p.y == b.tileY() && p.rotation == b.rotation && p.block == alu)), "a plan's rotation differs from its belt");
    }
}
