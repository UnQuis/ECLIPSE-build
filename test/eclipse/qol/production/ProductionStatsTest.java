package eclipse.qol.production;

import eclipse.content.machines.*;
import eclipse.content.machines.RecipeCrafter.*;
import eclipse.content.machines.assembler.*;
import eclipse.content.machines.flarestack.*;
import eclipse.content.machines.gearpress.*;
import eclipse.content.machines.sulfuricacidplant.*;
import eclipse.content.machines.wastewatertreatmentplant.*;
import eclipse.test.*;
import eclipse.ui.*;
import mindustry.content.*;
import mindustry.game.*;
import org.junit.jupiter.api.*;

import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.water.Water.*;
import static eclipse.test.TestGame.*;
import static org.junit.jupiter.api.Assertions.*;

/** The production panel's numbers: rates, history, totals, power, who makes and uses what, and stopped machines. */
class ProductionStatsTest{

    @BeforeAll
    static void boot(){
        TestGame.boot();
    }

    /** A Gear Press making 2 copper gears/s from 4 copper/s into a void, and an Assembler with no inputs. */
    static RecipeBuild[] pressAndIdleAssembler(){
        world(40, 40);
        ProductionStats.clear();
        RecipeBuild press = (RecipeBuild)place(GearPress.gearPress, 10, 10);
        press.configure(copperGear);
        itemSource(9, 10, Items.copper);
        place(Blocks.powerSource, 10, 12);
        place(Blocks.itemVoid, 12, 10);
        RecipeBuild idle = (RecipeBuild)place(Assembler.assembler, 25, 25);
        idle.configure(rotor);
        place(Blocks.powerSource, 25, 27);
        return new RecipeBuild[]{press, idle};
    }

    /** Ten seconds of play, sampled twice a second as the panel does. */
    static void play(){
        for(int i = 0; i < 600; i++){
            step(1);
            if(i % 30 == 0) ProductionStats.sample(Team.sharded);
        }
    }

    @Test
    void ratesHistoryTotalsAndPowerMatchWhatTheMachinesDo(){
        pressAndIdleAssembler();
        play();
        float gears = ProductionStats.made.rate.get(copperGear, 0f);
        assertEquals(2f, gears, 0.25f, "copper gears made per second");
        assertEquals(4f, ProductionStats.used.rate.get(Items.copper, 0f), 0.5f, "copper used per second");
        float[] history = ProductionStats.made.history(copperGear);
        assertEquals(20, history.length, "one history value per sample");
        assertEquals(gears, history[history.length - 1], 0.001f, "the history's last value is the current rate");
        float total = ProductionStats.made.total.get(copperGear, 0f);
        assertTrue(total >= 15f && total <= 21f, () -> "total made " + total + ", expected about 18-20 over 10 s");
        assertEquals(30f, ProductionStats.powerByConsumer.get(GearPress.gearPress, 0f), 0.5f, "the gear press's draw (tier I)");
        //the total power used is what consumers draw, not the grid's internal counters
        assertEquals(30f, ProductionStats.powerUsed, 1f, "power used");
    }

    @Test
    void theBreakdownNamesWhoMakesAndUsesEachMaterialAndWhatStopped(){
        RecipeBuild[] machines = pressAndIdleAssembler();
        play();
        assertEquals(2f, ProductionStats.made.by.get(copperGear).get(GearPress.gearPress, 0f), 0.25f, "gears made by the press");
        assertEquals(4f, ProductionStats.used.by.get(Items.copper).get(GearPress.gearPress, 0f), 0.5f, "copper used by the press");
        assertEquals(1, ProductionStats.made.byCount.get(copperGear).get(GearPress.gearPress, 0), "presses counted");
        assertEquals(2, ProductionStats.crafters, "machines");
        assertEquals(1, ProductionStats.running, "machines running");
        assertEquals(1, ProductionStats.stalls.size, "groups of stopped machines");
        assertSame(Assembler.assembler, ProductionStats.stalls.first().block, "the stopped machine");

        //the stopped-machine overlay marks the idle assembler only
        StallOverlay.scan(Team.sharded);
        assertTrue(StallOverlay.stalledContains(machines[1]), "the idle assembler isn't marked");
        assertFalse(StallOverlay.stalledContains(machines[0]), "the working press is marked");
    }

    @Test
    void onlyRecoveredMaterialsCountAsRecovered(){
        world(40, 40);
        ProductionStats.clear();
        place(WastewaterTreatmentPlant.wastewaterTreatmentPlant, 18, 18);
        place(Blocks.liquidSource, 17, 18).configure(wastewater);
        place(Blocks.powerSource, 18, 20);
        place(Blocks.liquidVoid, 20, 18);
        place(Blocks.itemVoid, 20, 19);
        RecipeBuild press = (RecipeBuild)place(GearPress.gearPress, 10, 10);
        press.configure(copperGear);
        itemSource(9, 10, Items.copper);
        place(Blocks.powerSource, 10, 12);
        place(Blocks.itemVoid, 12, 10);
        play();
        float water = ProductionStats.made.rate.get(purifiedWater, 0f);
        assertTrue(water > 0f, "the wastewater plant made no purified water");
        assertEquals(water, ProductionStats.recovered.rate.get(purifiedWater, 0f), 0.01f, "purified water from wastewater is recovered");
        assertTrue(ProductionStats.made.rate.get(copperGear, 0f) > 0f, "the gear press made nothing");
        assertEquals(0f, ProductionStats.recovered.rate.get(copperGear, 0f), "copper gears counted as recovered");

        //regenerating spent acid recovers; burning sulfur and flaring don't
        RecipeCrafter acidPlant = (RecipeCrafter)SulfuricAcidPlant.sulfuricAcidPlant, flare = (RecipeCrafter)FlareStack.flareStack;
        assertTrue(acidPlant.recipes.contains(Recipe::recovers), "the acid plant's regeneration doesn't recover");
        assertFalse(acidPlant.recipes.contains(r -> r.recovers() && r.inputs.length > 0), "burning sulfur counts as recovery");
        assertFalse(flare.recipes.contains(Recipe::recovers), "flaring counts as recovery");
    }
}
