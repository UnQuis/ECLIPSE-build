package eclipse.qol.blocksearch;

import arc.struct.*;
import eclipse.content.machines.gearpress.*;
import eclipse.content.machines.vacuumfreezer.*;
import eclipse.test.*;
import mindustry.content.*;
import mindustry.world.*;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

/** The build menu search: words match in any order, across every tab. */
class BlockSearchTest{

    @BeforeAll
    static void boot(){
        TestGame.boot();
    }

    @Test
    void wordsMatchInAnyOrderAcrossTabs(){
        assertTrue(BlockSearch.matches("press gear").contains(GearPress.gearPress), "'press gear' misses the Gear Press");
        assertTrue(BlockSearch.matches("FREEZER").contains(VacuumFreezer.vacuumFreezer), "'FREEZER' misses the Vacuum Freezer");
        assertTrue(BlockSearch.matches("  ").isEmpty(), "an empty search found blocks");
        Seq<Block> conveyors = BlockSearch.matches("conveyor");
        assertTrue(conveyors.contains(Blocks.conveyor) && conveyors.size >= 5, () -> "'conveyor' found " + conveyors);
    }
}
