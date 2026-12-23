package eclipse.content.augments;

import arc.math.geom.*;
import eclipse.content.augments.AugmentationCoupler.*;
import eclipse.content.augments.augmentationcoupler.*;
import eclipse.content.augments.augmentationhub.*;
import eclipse.content.machines.RecipeCrafter.*;
import eclipse.content.machines.advancedmoduleassembler.*;
import eclipse.content.machines.assembler.*;
import eclipse.content.machines.fissionreactor.*;
import eclipse.content.machines.gearpress.*;
import eclipse.qol.production.*;
import eclipse.systems.*;
import eclipse.test.*;
import mindustry.content.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.world.*;
import org.junit.jupiter.api.*;

import static eclipse.content.augments.deepmining.DeepMining.*;
import static eclipse.content.augments.outputamplifier.OutputAmplifier.*;
import static eclipse.content.augments.poweroptimizer.PowerOptimizer.*;
import static eclipse.content.augments.precisionfabricator.PrecisionFabricator.*;
import static eclipse.content.augments.productionaccelerator.ProductionAccelerator.*;
import static eclipse.content.augments.superconductingbusbar.SuperconductingBusbar.*;
import static eclipse.content.augments.thermalrecovery.ThermalRecovery.*;
import static eclipse.content.materials.aetherite.Aetherite.*;
import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.nuclear.Nuclear.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static eclipse.test.TestGame.*;
import static mindustry.Vars.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Augmentation: modules in a coupler change the machine it points at. Most tests run a pair of identical machines, one
 * with the module, and compare. The vanilla Silicon Smelter shows modules work on vanilla machines too.
 */
class AugmentationTest{

    @BeforeAll
    static void boot(){
        TestGame.boot();
    }

    /** A 2x2 crafter at (x, y) fed from two item sources (west), powered from the south, emptying into a container (east). */
    static Building machine(int x, int y, Block block, Item in1, Item in2){
        Building b = place(block, x, y);
        itemSource(x - 1, y, in1);
        itemSource(x - 1, y + 1, in2);
        place(Blocks.powerSource, x, y - 1);
        place(Blocks.container, x + 2, y);
        return b;
    }

    static Building smelter(int x, int y){
        return machine(x, y, Blocks.siliconSmelter, Items.sand, Items.coal);
    }

    /** A Pneumatic Drill on copper ore, emptying into a container (east). It needs no power; its coupler does. */
    static Building drill(int x, int y){
        for(int dx = 0; dx < 2; dx++) for(int dy = 0; dy < 2; dy++) world.tile(x + dx, y + dy).setOverlay(Blocks.oreCopper);
        Building b = place(Blocks.pneumaticDrill, x, y);
        place(Blocks.container, x + 2, y);
        place(Blocks.powerSource, x - 1, y + 2);
        return b;
    }

    /** A coupler at (x, y) pointed at the target, holding the module (if any). */
    static CouplerBuild coupler(int x, int y, Building target, AugmentModule module){
        CouplerBuild c = (CouplerBuild)place(AugmentationCouplerDefinition.augmentationCoupler, x, y);
        c.configure(new Point2(target.tileX() - x, target.tileY() - y));
        if(module != null) c.items.add(module, 1);
        return c;
    }

    static int made(Building machine, Item item){
        return world.build(machine.tileX() + 2, machine.tileY()).items.get(item) + machine.items.get(item);
    }

    @Test
    void aProductionAcceleratorSpeedsUpVanillaAndEclipseMachines(){
        world(60, 30);
        Building plain = smelter(5, 5), boosted = smelter(15, 5);
        CouplerBuild c = coupler(15, 7, boosted, productionAccelerator3);
        Building press = machine(25, 5, GearPress.gearPress, Items.copper, Items.copper), fastPress = machine(35, 5, GearPress.gearPress, Items.copper, Items.copper);
        press.configure(copperGear);
        fastPress.configure(copperGear);
        coupler(35, 7, fastPress, productionAccelerator3);
        step(60 * 24);
        assertEquals(1.35f, made(boosted, Items.silicon) / (float)made(plain, Items.silicon), 0.08f, "silicon with Accelerator III against without");
        assertEquals(1.35f, made(fastPress, copperGear) / (float)made(press, copperGear), 0.1f, "copper gears with Accelerator III against without");
        //the coupler draws a flat cost plus a share of the machine's own draw (the smelter's 0.5 per tick)
        assertEquals(productionAccelerator3.flatPowerCost + productionAccelerator3.relativePowerCost * 0.5f, c.powerUse(), 0.01f, "coupler power per tick");
    }

    @Test
    void acceleratorsOnOneMachineStackWithDiminishingReturns(){
        //three Accelerator II: 1 + 0.2 + 0.1 + 0.05
        world(30, 30);
        Building smelter = smelter(10, 10);
        coupler(10, 12, smelter, productionAccelerator2);
        coupler(11, 12, smelter, productionAccelerator2);
        coupler(11, 9, smelter, productionAccelerator2);
        step(10);
        assertEquals(1.35f, smelter.timeScale(), 0.01f, "speed");
    }

    @Test
    void aHubHoldsSeveralModulesForOneMachine(){
        //two Accelerator III in one hub: 1 + 0.35 + 0.175
        world(30, 30);
        Building smelter = smelter(10, 10);
        CouplerBuild hub = (CouplerBuild)place(AugmentationHub.augmentationHub, 10, 12);
        hub.configure(new Point2(0, -2));
        hub.items.add(productionAccelerator3, 2);
        step(10);
        assertEquals(1.525f, smelter.timeScale(), 0.01f, "speed");
        assertTrue(hub.acceptItem(hub, productionAccelerator1), "the hub refused a third module");
    }

    @Test
    void aPowerOptimizerRefundsAShareOfTheMachinesDraw(){
        world(30, 30);
        CouplerBuild c = coupler(10, 12, smelter(10, 10), powerOptimizer3);
        step(60);
        assertEquals(0.5f * 0.30f, c.getPowerProduction(), 0.005f, "power refunded per tick (30% of the smelter's 0.5)");
    }

    @Test
    void modulesOnlyFitMachinesTheyCanWorkOn(){
        world(30, 30);
        CouplerBuild onDrill = coupler(10, 12, place(Blocks.mechanicalDrill, 10, 10), null);
        CouplerBuild onBattery = coupler(14, 11, place(Blocks.battery, 14, 10), null);
        assertFalse(onDrill.acceptItem(onDrill, powerOptimizer1), "a power optimizer fits a drill that uses no power");
        assertTrue(onDrill.acceptItem(onDrill, productionAccelerator1), "an accelerator doesn't fit a drill");
        assertFalse(onBattery.acceptItem(onBattery, productionAccelerator1), "an accelerator fits a battery");
        assertFalse(onDrill.acceptItem(onDrill, Items.copper), "a coupler takes copper");
    }

    @Test
    void aCouplerLetsGoOfADestroyedMachineAndPicksUpItsReplacement(){
        world(30, 30);
        Building doomed = smelter(10, 10);
        CouplerBuild c = coupler(10, 12, doomed, productionAccelerator1);
        step(10);
        world.tile(10, 10).remove();
        step(10);
        assertNull(c.target, "still linked to the destroyed machine");
        assertTrue(Augmentation.couplers(doomed).isEmpty(), "the destroyed machine still lists the coupler");
        Building rebuilt = place(Blocks.siliconSmelter, 10, 10);
        step(10);
        assertSame(rebuilt, c.target, "didn't link to the rebuilt machine");
        assertTrue(rebuilt.timeScale() > 1f, "the rebuilt machine isn't boosted");
    }

    @Test
    void aCouplerTakesNoMoreModulesThanItHasSlotsAndUnloadersCanTakeThemOut(){
        world(30, 30);
        CouplerBuild c = (CouplerBuild)place(AugmentationCouplerDefinition.augmentationCoupler, 10, 10);
        int slots = ((AugmentationCoupler)c.block).slots;
        //a stack dropped by a player or a logistics robot
        assertEquals(slots, c.acceptStack(powerOptimizer1, 10, null), "modules taken from a stack into an empty coupler");
        c.items.add(powerOptimizer1, 1);
        assertEquals(0, c.acceptStack(powerOptimizer1, 10, null), "modules taken into a full coupler");
        //onto a conveyor: vanilla unloaders never unload into storage blocks
        place(Blocks.unloader, 11, 10);
        place(Blocks.conveyor, 12, 10, 0);
        Building box = place(Blocks.container, 13, 10);
        step(120);
        assertEquals(0, c.items.total(), "the module is still in the coupler");
        assertEquals(1, box.items.get(powerOptimizer1), "the module in the container");
    }

    @Test
    void aModuleAssemblerUsesExactlyOneRecipePerModule(){
        world(30, 30);
        ModuleAssembler.AssemblerBuild assembler = (ModuleAssembler.AssemblerBuild)place(AdvancedModuleAssembler.advancedModuleAssembler, 10, 10);
        assembler.configure(productionAccelerator3);
        for(ItemStack s : productionAccelerator3.recipe) assembler.items.add(s.item, 20);
        place(Blocks.powerSource, 8, 10);
        step(60 * 24);
        assertEquals(1, assembler.items.get(productionAccelerator3), "modules made");
        for(ItemStack s : productionAccelerator3.recipe) assertEquals(20 - s.amount, assembler.items.get(s.item), () -> s.item.name + " left of 20");
    }

    @Test
    void anOutputAmplifierGivesMorePerCycleAtLowerSpeed(){
        //Amplifier III: 1.3 silicon per cycle at 0.8x
        world(30, 30);
        Building smelter = smelter(10, 10);
        CouplerBuild c = coupler(10, 12, smelter, outputAmplifier3);
        step(60 * 24);
        assertTrue(c.cycles > 0, "no cycles counted");
        assertEquals(1.3f, made(smelter, Items.silicon) / (float)c.cycles, 0.08f, "silicon per cycle");
        assertEquals(0.8f, smelter.timeScale(), 0.01f, "speed");
    }

    @Test
    void anAmplifierAndAFabricatorCantWorkOnTheSameMachine(){
        //the first attached wins; the second reports the conflict
        world(30, 30);
        Building smelter = smelter(10, 10);
        coupler(10, 12, smelter, outputAmplifier2);
        CouplerBuild second = coupler(11, 12, smelter, precisionFabricator2);
        step(10);
        Augmentation.Effects e = Augmentation.effects(smelter);
        assertEquals(0f, e.inputSaving, "the fabricator wasn't blocked");
        assertTrue(e.yield > 0f, "the amplifier stopped working");
        assertTrue(second.hasConflict(), "the conflict isn't reported");
    }

    @Test
    void speedBonusesAndPenaltiesAddUp(){
        //Accelerator III (+35%) with Amplifier III (-20%): 1.15x
        world(30, 30);
        Building smelter = smelter(10, 10);
        coupler(10, 12, smelter, productionAccelerator3);
        coupler(11, 12, smelter, outputAmplifier3);
        step(10);
        assertEquals(1.15f, smelter.timeScale(), 0.01f, "speed");
    }

    @Test
    void aPrecisionFabricatorSavesInputs(){
        //a fixed stock of 10 sand and 5 coal makes exactly 6 silicon with Fabricator III (5 without)
        world(30, 30);
        Building smelter = place(Blocks.siliconSmelter, 10, 10);
        smelter.items.add(Items.sand, 10);
        smelter.items.add(Items.coal, 5);
        place(Blocks.powerSource, 10, 9);
        Building box = place(Blocks.container, 12, 10);
        coupler(10, 12, smelter, precisionFabricator3);
        step(60 * 24);
        assertEquals(6, box.items.get(Items.silicon) + smelter.items.get(Items.silicon), "silicon made");
    }

    @Test
    void deepMiningSpeedsUpADrill(){
        world(30, 30);
        Building drill = drill(10, 10);
        coupler(10, 12, drill, deepMining3);
        step(10);
        assertEquals(1.6f, drill.timeScale(), 0.01f, "speed with Deep Mining III");
    }

    @Test
    void thermalRecoveryTurnsAMachinesHeatIntoPower(){
        //a Fission Reactor's 80 heat x 30% x 0.15 = 3.6 power per tick
        world(30, 30);
        Building reactor = place(FissionReactor.fissionReactor, 10, 10, 0);
        itemSource(8, 10, thoriumFuelRod);
        place(Blocks.container, 9, 7);
        CouplerBuild c = coupler(10, 12, reactor, thermalRecovery3);
        step(60 * 30); //the reactor's heat climbs 0.05 per tick, so it takes 27 s to reach 80
        assertEquals(3.6f, c.getPowerProduction(), 0.01f, "power per tick");
    }

    @Test
    void aSuperconductingBusbarReplacesTheLiquidNitrogenOfSuperconductingMotors(){
        world(40, 30);
        RecipeBuild plain = motorAssembler(10), coupled = motorAssembler(25);
        coupler(25, 12, coupled, superconductingBusbar);
        place(Blocks.powerSource, 25, 13);
        step(300);
        assertEquals(0f, plain.efficiency, "ran without liquid nitrogen or a busbar");
        assertTrue(coupled.efficiency > 0f, () -> "the busbar didn't free it: " + MachineStatus.of(coupled).text());
    }

    /** An Assembler at (x, 10) making superconducting motors from its three items, with no liquid nitrogen. */
    static RecipeBuild motorAssembler(int x){
        RecipeBuild a = (RecipeBuild)place(Assembler.assembler, x, 10, 0);
        a.configure(superconductingMotor);
        itemSource(x - 2, 9, superconductor);
        itemSource(x - 2, 10, superalloyPlate);
        itemSource(x - 2, 11, titaniumRod);
        place(Blocks.powerSource, x + 2, 10);
        return a;
    }
}
