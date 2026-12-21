package eclipse.content.power;

import arc.struct.*;
import arc.util.*;
import eclipse.content.machines.RecipeCrafter;
import eclipse.content.machines.biofuelengine.*;
import eclipse.content.machines.blastfurnace.*;
import eclipse.content.machines.breederreactor.*;
import eclipse.content.machines.combinedcycleturbine.*;
import eclipse.content.machines.electricheater.*;
import eclipse.content.machines.fissionreactor.*;
import eclipse.content.machines.fusionreactor.*;
import eclipse.content.machines.hydrogenfuelcell.*;
import eclipse.content.machines.industrialboiler.*;
import eclipse.content.machines.industrialheater.*;
import eclipse.content.machines.methaneturbine.*;
import eclipse.content.machines.solarfarm.*;
import eclipse.content.machines.steamturbine.*;
import eclipse.content.machines.sulfuricacidplant.*;
import eclipse.content.power.aetheritecapacitor.*;
import eclipse.content.power.flowbattery.*;
import eclipse.content.power.heatexchanger.*;
import eclipse.content.power.industrialbattery.*;
import eclipse.content.power.lithiumbattery.*;
import eclipse.content.power.thermalstorage.*;
import eclipse.qol.production.*;
import eclipse.systems.*;
import eclipse.test.*;
import mindustry.content.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.heat.*;
import mindustry.world.blocks.heat.HeatConductor.*;
import mindustry.world.blocks.power.*;
import mindustry.world.blocks.power.PowerGenerator.*;
import mindustry.world.blocks.production.HeatCrafter.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;

import java.util.stream.*;

import static eclipse.content.materials.airgases.AirGases.*;
import static eclipse.content.materials.biology.Biology.*;
import static eclipse.content.materials.lithium.Lithium.*;
import static eclipse.content.materials.nuclear.Nuclear.*;
import static eclipse.content.materials.petrochemicals.Petrochemicals.*;
import static eclipse.content.materials.water.Water.*;
import static eclipse.test.TestGame.*;
import static mindustry.Vars.*;
import static org.junit.jupiter.api.Assertions.*;

/** Generators make power from their fuel, heaters make heat, batteries charge, and heat travels through conductors. */
class PowerTest{

    @BeforeAll
    static void boot(){
        TestGame.boot();
    }

    /**
     * The block at the middle of a fresh world with its inputs (liquid and item sources, a power source when powered) on
     * its west and south sides, and voids on the north side for whatever it gives off.
     */
    static Building rig(Block block, Object[] inputs, boolean powered){
        world(30, 30);
        int x = 15, y = 15, lo = (block.size - 1) / 2, left = x - lo, bottom = y - lo, right = left + block.size - 1, top = bottom + block.size - 1;
        Building b = place(block, x, y);
        Seq<int[]> slots = new Seq<>();
        for(int ty = bottom; ty <= top; ty++) slots.add(new int[]{left - 1, ty});
        for(int tx = left; tx <= right; tx++) slots.add(new int[]{tx, bottom - 1});
        int slot = 0;
        for(Object in : inputs){
            int[] p = slots.get(slot++);
            if(in instanceof Liquid l) liquidSource(p[0], p[1], l);
            else itemSource(p[0], p[1], (Item)in);
        }
        if(powered){
            int[] p = slots.get(slot);
            place(Blocks.powerSource, p[0], p[1]);
        }
        place(Blocks.liquidVoid, left, top + 1);
        place(Blocks.itemVoid, right + (block.size == 1 ? 1 : 0), top + (block.size == 1 ? 0 : 1));
        return b;
    }

    static Stream<Arguments> generators(){
        TestGame.boot();
        return Stream.of(
            Arguments.of("hydrogen fuel cell", HydrogenFuelCell.hydrogenFuelCell, new Object[]{Liquids.hydrogen, oxygen}, false),
            Arguments.of("methane turbine", MethaneTurbine.methaneTurbine, new Object[]{methane}, false),
            Arguments.of("biofuel engine on biofuel", BiofuelEngine.biofuelEngine, new Object[]{biofuel}, false),
            Arguments.of("biofuel engine on diesel", BiofuelEngine.biofuelEngine, new Object[]{diesel}, false),
            Arguments.of("biofuel engine on hydrotreated naphtha", BiofuelEngine.biofuelEngine, new Object[]{hydrotreatedNaphtha}, false),
            Arguments.of("steam turbine", SteamTurbine.steamTurbine, new Object[]{eclipse.content.materials.water.Water.steam}, false),
            Arguments.of("combined cycle turbine", CombinedCycleTurbineDefinition.combinedCycleTurbine, new Object[]{methane}, false),
            Arguments.of("solar farm", SolarFarm.solarFarm, new Object[]{}, false),
            Arguments.of("fusion reactor", FusionReactor.fusionReactor, new Object[]{deuterium, liquidNitrogen, lithium}, true),
            Arguments.of("vanilla combustion generator on biomass", Blocks.combustionGenerator, new Object[]{biomass}, false)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("generators")
    void aGeneratorMakesPowerFromItsFuel(String name, Block block, Object[] inputs, boolean powered){
        Building b = rig(block, inputs, powered);
        step(60 * 10);
        assertTrue(((GeneratorBuild)b).productionEfficiency > 0f, () -> "not generating: " + MachineStatus.of(b).text());
    }

    static Stream<Arguments> heaters(){
        TestGame.boot();
        return Stream.of(
            Arguments.of("industrial heater", IndustrialHeater.industrialHeater, new Object[]{methane}, false),
            Arguments.of("electric heater", ElectricHeater.electricHeater, new Object[]{}, true),
            Arguments.of("fission reactor", FissionReactor.fissionReactor, new Object[]{thoriumFuelRod}, false),
            Arguments.of("breeder reactor", BreederReactor.breederReactor, new Object[]{liquidSodium, thoriumFuelRod}, false),
            Arguments.of("combined cycle turbine", CombinedCycleTurbineDefinition.combinedCycleTurbine, new Object[]{methane}, false)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("heaters")
    void aHeaterMakesHeat(String name, Block block, Object[] inputs, boolean powered){
        Building b = rig(block, inputs, powered);
        step(60 * 10);
        assertTrue(((HeatBlock)b).heat() > 0f, () -> "no heat: " + MachineStatus.of(b).text());
    }

    static Stream<Block> batteries(){
        TestGame.boot();
        return Stream.of(IndustrialBattery.industrialBattery, LithiumBattery.lithiumBattery, FlowBattery.flowBattery, AetheriteCapacitor.aetheriteCapacitor);
    }

    @ParameterizedTest
    @MethodSource("batteries")
    void aBatteryCharges(Block battery){
        Building b = rig(battery, new Object[]{}, true);
        step(60 * 5);
        assertTrue(b.power.status > 0f, "not charging");
    }

    @Test
    void aFissionReactorRunsFourSteamTurbinesThroughOneBoiler(){
        world(40, 30);
        place(FissionReactor.fissionReactor, 10, 15, 0);
        itemSource(8, 15, thoriumFuelRod);
        place(Blocks.itemVoid, 9, 13); //takes the spent rods
        place(IndustrialBoiler.industrialBoiler, 13, 15);
        liquidSource(12, 13, purifiedWater);
        Seq<Building> turbines = Seq.with(place(SteamTurbine.steamTurbine, 16, 15), place(SteamTurbine.steamTurbine, 13, 18));
        //the other two through a liquid router; conduits lead into them, so the water they give back can't reach the router
        place(Blocks.conduit, 14, 13, 3);
        place(Blocks.conduit, 14, 12, 3);
        place(Blocks.liquidRouter, 14, 11);
        place(Blocks.conduit, 13, 11, 2);
        place(Blocks.conduit, 15, 11, 0);
        turbines.add(place(SteamTurbine.steamTurbine, 11, 11));
        turbines.add(place(SteamTurbine.steamTurbine, 17, 11));
        step(60 * 40); //the reactor's heat takes 27 s to reach 80
        float perSecond = turbines.sumf(t -> ((GeneratorBuild)t).productionEfficiency * ((PowerGenerator)t.block).powerProduction) * 60f;
        assertEquals(5600f, perSecond, 100f, "power from the four turbines");
    }

    @Test
    void aBreederReactorDrivesABoilerAtFullSpeed(){
        //a 4x4 heater: the boiler touches 3 of its 4 front tiles and gets 3/4 of its heat
        world(30, 30);
        place(BreederReactor.breederReactor, 10, 15, 0);
        itemSource(8, 15, thoriumFuelRod);
        liquidSource(8, 16, liquidSodium);
        place(Blocks.itemVoid, 9, 13);
        HeatCrafterBuild boiler = (HeatCrafterBuild)place(IndustrialBoiler.industrialBoiler, 14, 15);
        step(60 * 115); //267 heat at 0.04 per tick takes 111 s
        assertEquals(200f, boiler.heat, 1f, "heat the boiler gets");
        assertEquals(20f, boiler.efficiencyScale(), 0.01f, "boiler speed");
    }

    @Test
    void aCombinedCycleTurbinesExhaustGivesABoilerTenHeat(){
        world(30, 30);
        place(CombinedCycleTurbineDefinition.combinedCycleTurbine, 10, 15, 0);
        liquidSource(8, 15, methane);
        place(Blocks.liquidVoid, 10, 18); //takes the flue gas
        HeatCrafterBuild boiler = (HeatCrafterBuild)place(IndustrialBoiler.industrialBoiler, 14, 15);
        step(60 * 10);
        assertEquals(10f, boiler.heat, 0.1f, "heat the boiler gets");
    }

    @Test
    void heatPassesThroughAHeatExchanger(){
        world(30, 30);
        place(Blocks.heatSource, 10, 15, 0);
        Building exchanger = place(HeatExchanger.heatExchanger, 12, 15, 0);
        step(60 * 5);
        assertTrue(((HeatConductorBuild)exchanger).heat > 0f, "no heat passed through");
    }

    @Test
    void aHeatExchangerHeatsTheBlastFurnaceItFaces(){
        world(30, 30);
        place(Blocks.heatSource, 10, 15, 0);
        place(HeatExchanger.heatExchanger, 12, 15, 0);
        Building furnace = place(BlastFurnace.blastFurnace, 15, 15, 0);
        step(60 * 5);
        assertTrue(((RecipeCrafter.RecipeBuild)furnace).heat > 0f, "no heat reached the furnace");
    }

    @Test
    void anAcidPlantsWasteHeatReachesAHeatExchangerBehindIt(){
        world(30, 30);
        Building plant = place(SulfuricAcidPlant.sulfuricAcidPlant, 10, 10, 0);
        plant.configure(RecipeCrafter.configOf(((RecipeCrafter)SulfuricAcidPlant.sulfuricAcidPlant).recipes.first(), 0));
        liquidSource(9, 10, oxygen);
        liquidSource(9, 11, purifiedWater);
        itemSource(10, 9, sulfur);
        place(Blocks.powerSource, 11, 9);
        place(Blocks.liquidTank, 11, 13); //takes the acid, so the plant keeps running
        Building exchanger = place(HeatExchanger.heatExchanger, 13, 10, 0);
        step(60 * 24);
        assertEquals(1.75f, ((HeatConductorBuild)exchanger).heat, 0.1f, "heat at the exchanger");
    }

    @Test
    void thermalStorageRidesThroughAHeaterOutage(){
        world(30, 30);
        place(Blocks.heatSource, 11, 12, 0);
        Building storage = place(ThermalStorageDefinition.thermalStorage, 12, 12, 0);
        step(60 * 7);
        float during = ((HeatConductorBuild)storage).heat;
        assertTrue(during > 0f, "no heat passed through");
        step(60);
        world.tile(11, 12).setNet(Blocks.air); //the heater is gone
        step(60 * 4);
        float after = ((HeatConductorBuild)storage).heat;
        assertTrue(after >= during * 0.99f, () -> "the heat dropped right after the heater went: " + Strings.fixed(during, 1) + " -> " + Strings.fixed(after, 1));
        assertTrue(((ThermalStorage.ThermalBuild)storage).stored > 0f, "the reservoir is empty after 4 s");
    }
}
