package eclipse.content.machines;

import arc.struct.*;
import arc.util.*;
import eclipse.content.augments.*;
import eclipse.content.logistics.catalystbank.*;
import eclipse.content.machines.RecipeCrafter.*;
import eclipse.content.machines.biofuelengine.*;
import eclipse.content.machines.blastfurnace.*;
import eclipse.content.machines.distillationcolumn.*;
import eclipse.content.machines.electricheater.*;
import eclipse.content.machines.flarestack.*;
import eclipse.content.machines.industrialboiler.*;
import eclipse.content.machines.industrialheater.*;
import eclipse.content.machines.methaneturbine.*;
import eclipse.content.machines.plasmatorch.*;
import eclipse.content.machines.pressurereactor.*;
import eclipse.content.machines.steamcracker.*;
import eclipse.content.machines.steamturbine.*;
import eclipse.content.machines.watertreatmentplant.*;
import eclipse.content.materials.syngas.*;
import eclipse.qol.production.*;
import eclipse.systems.*;
import eclipse.test.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.heat.*;
import mindustry.world.blocks.power.*;
import mindustry.world.blocks.production.*;
import mindustry.world.consumers.*;
import org.junit.jupiter.api.*;

import static eclipse.content.materials.acids.Acids.*;
import static eclipse.content.materials.airgases.AirGases.*;
import static eclipse.content.materials.catalysts.SpentCatalysts.*;
import static eclipse.content.materials.glass.Glass.*;
import static eclipse.content.materials.nitrogenchemistry.NitrogenChemistry.*;
import static eclipse.content.materials.petrochemicals.Petrochemicals.*;
import static eclipse.content.materials.platinum.Platinum.*;
import static eclipse.content.materials.polymers.Polymers.*;
import static eclipse.content.materials.preciousmetals.PreciousMetals.*;
import static eclipse.content.materials.water.Water.*;
import static eclipse.test.TestGame.*;
import static mindustry.Vars.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * The chemistry rules: the energy model (heat is never free, never worth more than the fuel or the reaction behind
 * it), and how chemical machines behave with their outputs, gases, catalysts and filters.
 */
class ChemistryTest{

    @BeforeAll
    static void boot(){
        TestGame.boot();
    }

    // ---- the energy model ----

    /**
     * Reaction energy of every heat-giving recipe, kJ per mole of its basis input. A new recipe that gives heat must be
     * added here, so its heat is checked against its chemistry. (A method, not a field: content exists only after boot.)
     */
    static ObjectMap<String, Object[]> reactionEnergy(){
        return ObjectMap.of(
            "eclipse-sulfuric-acid-plant/eclipse-sulfuric-acid", new Object[]{528f, sulfur},
            "eclipse-sulfuric-acid-plant/eclipse-sulfur-dioxide", new Object[]{297f, sulfur},
            "eclipse-absorption-tower/eclipse-sulfuric-acid", new Object[]{99f, sulfurDioxide},
            "eclipse-pressure-reactor/eclipse-nitrogen-dioxide", new Object[]{284f, ammonia},
            "eclipse-chemical-reactor/eclipse-hydrochloric-acid", new Object[]{185f, Liquids.hydrogen},
            "eclipse-chemical-reactor/eclipse-vinyl-chloride", new Object[]{239f, ethylene},
            "eclipse-chemical-reactor/eclipse-sulfur-dioxide", new Object[]{518f, hydrogenSulfide}
        );
    }

    /** The material loops (machine/recipe, one turn each); none may give heat for nothing. */
    static final String[][] loops = {
        {"eclipse-sulfuric-acid-plant/eclipse-spent-sulfuric-acid", "eclipse-absorption-tower/eclipse-sulfuric-acid", "eclipse-electrolyzer/eclipse-chromium"},
        {"eclipse-blast-furnace/eclipse-spent-pickle-liquor"},
        {"eclipse-steam-cracker/eclipse-vinyl-chloride", "eclipse-chemical-reactor/eclipse-vinyl-chloride"},
        {"eclipse-pressure-reactor/eclipse-nitrogen-dioxide", "eclipse-absorption-tower/eclipse-nitric-acid"},
        {"eclipse-pressure-reactor/eclipse-nitrogen-dioxide", "eclipse-blast-furnace/eclipse-spent-platinum"},
    };

    /**
     * Power per second one heat level is worth: what an Industrial Boiler at its heat requirement and the Steam Turbines
     * its steam feeds make per level, plus the best Thermal Recovery module on the heat source.
     */
    static float heatValue(){
        HeatCrafter boiler = (HeatCrafter)IndustrialBoiler.industrialBoiler;
        ConsumeGenerator turbine = (ConsumeGenerator)SteamTurbine.steamTurbine;
        float turbineSteam = ((ConsumeLiquid)Structs.find(turbine.consumers, c -> c instanceof ConsumeLiquid)).amount;
        float boilerValue = boiler.outputLiquid.amount / boiler.heatRequirement / turbineSteam * turbine.powerProduction * 60f;
        float recovery = 0f;
        for(Item i : content.items()) if(i instanceof AugmentModule m) recovery = Math.max(recovery, m.thermalRecovery);
        return boilerValue + recovery * AugmentationCoupler.heatToPower * 60f;
    }

    /** What the best generator gets from one unit of a fuel, without recovering its exhaust heat. */
    static float fuelValue(Liquid fuel){
        float best = 0f;
        for(Block b : content.blocks()){
            if(!(b instanceof PowerGenerator g)) continue;
            for(Consume c : b.consumers) if(c instanceof ConsumeLiquid cl && cl.liquid == fuel && !c.optional) best = Math.max(best, g.powerProduction / cl.amount);
        }
        return best;
    }

    @Test
    void powerNeverTurnsIntoHeatForFree(){
        //every block that makes heat from power alone, vanilla Erekir's too, costs more than the heat is worth
        float worth = heatValue();
        for(Block b : content.blocks()){
            if(!(b instanceof HeatProducer hp) || hp.heatOutput <= 0f || b.consPower == null) continue;
            if(Structs.contains(b.consumers, c -> !(c instanceof ConsumePower))) continue; //fuel-fired: see the next test
            float perLevel = b.consPower.usage * 60f / hp.heatOutput;
            assertTrue(perLevel > worth, () -> b.name + " makes heat at " + Strings.autoFixed(perLevel, 1) + " power/s per level, at most what heat is worth (" + Strings.autoFixed(worth, 1) + ")");
        }
    }

    @Test
    void fuelHeatIsNeverWorthMoreThanTheFuel(){
        float worth = heatValue();
        for(Block b : content.blocks()){
            if(!(b instanceof HeatProducer hp) || hp.heatOutput <= 0f) continue;
            for(Consume c : b.consumers){
                if(!(c instanceof ConsumeLiquid cl) || c.optional || fuelValue(cl.liquid) <= 0f) continue;
                float heat = hp.heatOutput * worth, fuel = cl.amount * 60f * fuelValue(cl.liquid);
                assertTrue(heat <= fuel, () -> b.name + " gives " + Strings.autoFixed(heat, 1) + "/s of heat from " + Strings.autoFixed(fuel, 1) + "/s of " + cl.liquid.name);
            }
        }
    }

    @Test
    void heatGivingRecipesStayBelowTheirReactionEnergy(){
        //a recipe's heat is worth at most 60% of its reaction energy, valued as methane's (890 kJ per mole is worth three units of methane)
        float worth = heatValue(), perKj = 3f * fuelValue(methane) / 890f;
        ObjectMap<String, Object[]> reactionEnergy = reactionEnergy();
        for(Block b : content.blocks()){
            if(!(b instanceof RecipeCrafter rc)) continue;
            for(Recipe r : rc.recipes){
                if(r.heatOut <= 0f) continue;
                String key = b.name + "/" + r.output().name;
                Object[] entry = reactionEnergy.get(key);
                assertNotNull(entry, () -> key + " gives heat but has no reaction energy in ChemistryTest.reactionEnergy");
                UnlockableContent basis = (UnlockableContent)entry[1];
                float molPerSecond = basis instanceof Liquid l ? Structs.find(r.liquidInputs, s -> s.liquid == l).amount * 60f / 3f
                    : Structs.find(r.inputs, s -> s.item == basis).amount / (r.time / 60f);
                float heat = r.heatOut * worth, allowed = 0.6f * (Float)entry[0] * molPerSecond * perKj;
                assertTrue(heat <= allowed, () -> key + " gives " + Strings.autoFixed(heat, 1) + "/s of heat, over 60% of its reaction energy (" + Strings.autoFixed(allowed, 1) + "/s)");
            }
        }
    }

    @Test
    void noRecoveryLoopGivesHeatForNothing(){
        float worth = heatValue();
        for(String[] loop : loops){
            float out = 0f, in = 0f;
            for(String step : loop){
                String[] parts = step.split("/");
                RecipeCrafter rc = (RecipeCrafter)content.block(parts[0]);
                Recipe r = rc == null ? null : rc.recipeOf("0:" + parts[1]);
                assertNotNull(r, () -> "loop step " + step + " not found");
                out += r.heatOut * worth;
                in += r.power() * 60f + r.heat * worth;
                for(LiquidStack s : r.liquidInputs) in += s.amount * 60f * fuelValue(s.liquid);
            }
            float gives = out, takes = in;
            assertTrue(gives < takes, () -> String.join(" -> ", loop) + " gives " + Strings.autoFixed(gives, 1) + "/s of heat for " + Strings.autoFixed(takes, 1) + "/s");
        }
    }

    // ---- outputs and gases ----

    @Test
    void eachLiquidProductLeavesByItsOwnSide(){
        //direct chlorination, heated from behind: vinyl chloride left, hydrochloric acid right, never mixed
        world(30, 30);
        RecipeBuild cracker = (RecipeBuild)place(SteamCracker.steamCracker, 10, 10, 0);
        cracker.configure(vinylChloride);
        place(Blocks.heatSource, 8, 10, 0);
        liquidSource(12, 9, ethylene);
        liquidSource(12, 10, chlorine);
        place(Blocks.powerSource, 12, 11);
        Building left = place(Blocks.liquidTank, 10, 13), right = place(Blocks.liquidTank, 10, 7);
        step(600);
        assertTrue(left.liquids.get(vinylChloride) >= 1f, "no vinyl chloride on the left");
        assertTrue(right.liquids.get(hydrochloricAcid) >= 1f, "no hydrochloric acid on the right");
        assertEquals(0f, left.liquids.get(hydrochloricAcid), "hydrochloric acid on the vinyl chloride side");
        assertEquals(0f, right.liquids.get(vinylChloride), "vinyl chloride on the hydrochloric acid side");
    }

    @Test
    void aToxicByproductWithNowhereToGoIsVentedAndTheMachineSaysSo(){
        for(Liquid gas : new Liquid[]{chlorine, nitrogenDioxide, sulfurDioxide, hydrogenSulfide}) assertTrue(Chemistry.toxic(gas), gas.name + " is not marked toxic");
        //a Distillation Column whose sour gas has no outlet: 3 a second into a 50-unit store is full after about 17 seconds
        world(30, 30);
        RecipeBuild column = (RecipeBuild)place(DistillationColumn.distillationColumn, 10, 10, 0);
        liquidSource(8, 10, Liquids.oil);
        place(Blocks.powerSource, 8, 11);
        place(Blocks.itemVoid, 8, 9);
        place(Blocks.liquidTank, 10, 13);
        place(Blocks.liquidTank, 10, 7);
        place(Blocks.liquidTank, 13, 10);
        step(1500);
        MachineStatus.Status status = MachineStatus.of(column);
        assertTrue(column.efficiency > 0f, () -> "stopped: " + status.text());
        assertEquals(MachineStatus.Kind.venting, status.kind, () -> "status: " + status.text());
        assertSame(hydrogenSulfide, status.content, "what it vents");
    }

    @Test
    void aFlareStackBurnsWhatArrivesAndNeverStopsOnItsExhaust(){
        world(12, 12);
        RecipeBuild flare = (RecipeBuild)place(FlareStack.flareStack, 5, 5);
        liquidSource(4, 5, methane);
        place(Blocks.powerSource, 6, 5);
        step(600);
        assertNotNull(flare.recipe, "it picked no recipe for the methane it is fed");
        assertSame(methane, flare.recipe.output(), "the recipe it picked");
        assertTrue(flare.efficiency > 0f, () -> "stopped: " + MachineStatus.of(flare).text());
    }

    @Test
    void thePlasmaTorchRecoversEveryWasteIntoSlagAndSyngas(){
        RecipeCrafter torch = (RecipeCrafter)PlasmaTorch.plasmaTorch;
        for(UnlockableContent waste : Chemistry.wastes){
            Recipe r = torch.recipes.find(x -> x.needs(waste));
            assertNotNull(r, () -> "nothing for " + waste.name);
            assertTrue(r.recovers() && !r.discharge, () -> waste.name + " doesn't count as recovered");
            assertTrue(r.makesLiquid(Liquids.slag) && r.makesLiquid(Syngas.syngas), () -> waste.name + " doesn't give slag and syngas");
        }
        assertEquals(Chemistry.wastes.size, torch.recipes.size, "one recipe per marked waste");
        assertTrue(((RecipeCrafter)PressureReactor.pressureReactor).recipes.contains(r -> r.usesLiquid(Syngas.syngas) && r.makesLiquid(methanol)), "syngas doesn't become methanol");
    }

    // ---- catalysts, filters and boosts ----

    /** A Pressure Reactor making polyethylene from an ethylene source, powered, at (10, 10). */
    static RecipeBuild polyethyleneReactor(){
        RecipeBuild reactor = (RecipeBuild)place(PressureReactor.pressureReactor, 10, 10, 0);
        reactor.configure(polyethylene);
        liquidSource(8, 10, ethylene);
        place(Blocks.powerSource, 8, 11);
        return reactor;
    }

    @Test
    void withoutItsCatalystAReactorMakesNothing(){
        world(20, 20);
        RecipeBuild reactor = polyethyleneReactor();
        Building box = place(Blocks.container, 12, 10);
        step(600);
        assertEquals(0, box.items.get(polyethylene), "polyethylene made without a polymer catalyst");
        assertEquals(0f, reactor.efficiency, "efficiency");
    }

    @Test
    void oneCatalystLastsTwelveCraftsAndTheSpentOneStaysInside(){
        world(20, 20);
        RecipeBuild reactor = polyethyleneReactor();
        reactor.items.add(polymerCatalyst, 1);
        Building box = place(Blocks.container, 12, 10);
        step(1200);
        assertEquals(12, box.items.get(polyethylene), "polyethylene from one catalyst");
        assertEquals(1, reactor.items.get(spentPolymerCatalyst), "spent catalyst waiting in the reactor for an unloader");
        assertEquals(0, box.items.get(spentPolymerCatalyst), "spent catalyst dumped with the product");
    }

    @Test
    void aCatalystBankRestocksTheReactorAndTakesTheSpentCatalyst(){
        world(20, 20);
        RecipeBuild reactor = polyethyleneReactor();
        Building box = place(Blocks.container, 10, 12);
        Building bank = place(CatalystBankDefinition.catalystBank, 12, 10);
        bank.items.add(polymerCatalyst, 5);
        assertFalse(bank.acceptItem(null, Items.sand), "the bank takes sand");
        step(1200);
        assertTrue(box.items.get(polyethylene) > 12, () -> "made " + box.items.get(polyethylene) + " polyethylene, no more than one catalyst gives");
        assertEquals(0, reactor.items.get(spentPolymerCatalyst), "spent catalyst left in the reactor");
        assertTrue(bank.items.get(spentPolymerCatalyst) >= 1, "no spent catalyst in the bank");
        assertEquals(0, bank.items.get(polyethylene), "the reactor dumped its product into the bank");
    }

    @Test
    void aFilterSpeedsTheMachineUpByHalf(){
        //Water Treatment Plant: purified water left (north), brine right (south); activated carbon is its filter
        world(20, 20);
        Building plant = place(WaterTreatmentPlant.waterTreatmentPlant, 10, 10, 0);
        plant.items.add(activatedCarbon, 5);
        liquidSource(9, 10, Liquids.water);
        place(Blocks.powerSource, 9, 11);
        place(Blocks.liquidTank, 11, 13);
        place(Blocks.liquidTank, 11, 8);
        step(300);
        assertEquals(1.5f, plant.efficiency, 0.01f, () -> "efficiency with activated carbon: " + MachineStatus.of(plant).text());
    }

    @Test
    void anOverheatedSteamCrackerRunsTwiceAsFast(){
        //a sandbox heat source gives far more than the cracker needs
        world(20, 20);
        RecipeBuild cracker = (RecipeBuild)place(SteamCracker.steamCracker, 10, 10, 0);
        cracker.configure(ethylene);
        place(Blocks.heatSource, 10, 12, 3);
        liquidSource(8, 10, naphtha);
        liquidSource(8, 11, purifiedWater);
        place(Blocks.powerSource, 8, 9);
        place(Blocks.liquidTank, 13, 10);
        step(300);
        assertEquals(2f, cracker.efficiency, 0.01f, () -> MachineStatus.of(cracker).text());
    }

    @Test
    void anIridiumCrucibleLowersTheHeatABlastFurnaceRecipeNeeds(){
        //soda-lime glass needs 6 heat; one Electric Heater gives 4
        world(40, 30);
        RecipeBuild plain = glassFurnace(10), lined = glassFurnace(25);
        lined.items.add(iridium, 1);
        step(300);
        assertEquals(0f, plain.efficiency, "ran on 4 heat without a crucible");
        assertEquals(MachineStatus.Kind.heatShort, MachineStatus.of(plain).kind, () -> "the plain furnace stopped for another reason: " + MachineStatus.of(plain).text());
        assertTrue(lined.efficiency > 0f, () -> "the crucible didn't lower the heat: " + MachineStatus.of(lined).text());
    }

    static RecipeBuild glassFurnace(int x){
        RecipeBuild f = (RecipeBuild)place(BlastFurnace.blastFurnace, x, 10, 0);
        f.configure(hotMetaglass);
        place(ElectricHeater.electricHeater, x - 3, 10, 0);
        place(Blocks.powerSource, x - 3, 12);
        place(Blocks.powerSource, x + 2, 11);
        itemSource(x + 2, 9, Items.sand);
        itemSource(x + 2, 10, sodaAsh);
        return f;
    }

    @Test
    void oxygenEnrichedBurnersGiveAQuarterMoreFromTheSameMethane(){
        world(30, 30);
        Building[] plain = new Building[2], enriched = new Building[2];
        Block[] burners = {MethaneTurbine.methaneTurbine, IndustrialHeater.industrialHeater};
        for(int i = 0; i < 2; i++){
            for(int k = 0; k < 2; k++){
                int x = 5 + k * 10, y = 5 + i * 10;
                Building b = place(burners[i], x, y, 0);
                liquidSource(x - 1, y, methane);
                place(Blocks.liquidVoid, x, y + 2);
                if(k == 1) liquidSource(x, y - 1, oxygen);
                (k == 0 ? plain : enriched)[i] = b;
            }
        }
        step(300);
        float p0 = ((ConsumeGenerator.ConsumeGeneratorBuild)plain[0]).productionEfficiency, p1 = ((ConsumeGenerator.ConsumeGeneratorBuild)enriched[0]).productionEfficiency;
        float h0 = ((HeatProducer.HeatProducerBuild)plain[1]).heat, h1 = ((HeatProducer.HeatProducerBuild)enriched[1]).heat;
        assertTrue(p0 > 0f && h0 > 0f, "the plain burners don't run");
        assertEquals(1.25f, p1 / p0, 0.01f, "turbine power with oxygen against without");
        assertEquals(1.25f, h1 / h0, 0.01f, "heater heat with oxygen against without");
        assertEquals(plain[0].efficiency, enriched[0].efficiency, "oxygen changed how fast the turbine burns methane");
    }

    @Test
    void reformateRunsAnEngineAtOneAndAHalfAndPoisonedReformingSaysSo(){
        world(30, 30);
        Building engine = place(BiofuelEngine.biofuelEngine, 4, 4);
        liquidSource(3, 4, reformate);
        RecipeBuild reformer = (RecipeBuild)place(PressureReactor.pressureReactor, 15, 15, 0);
        reformer.configure(naphtha); //plain naphtha, not hydrotreated: the platinum is poisoned, but it runs
        reformer.items.add(platinum, 2);
        liquidSource(13, 15, naphtha);
        place(Blocks.powerSource, 13, 16);
        place(Blocks.liquidTank, 15, 18);
        place(Blocks.liquidTank, 15, 12);
        step(300);
        assertEquals(1.5f, ((ConsumeGenerator.ConsumeGeneratorBuild)engine).productionEfficiency, 0.01f, "engine efficiency on reformate");
        MachineStatus.Status status = MachineStatus.of(reformer);
        assertEquals(MachineStatus.Kind.working, status.kind, () -> "reformer: " + status.text());
        assertSame(naphtha, status.poisonedBy, "what the status says poisons it");
    }
}
