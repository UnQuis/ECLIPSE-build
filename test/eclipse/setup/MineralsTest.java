package eclipse.setup;

import arc.struct.*;
import eclipse.content.machines.*;
import eclipse.content.machines.RecipeCrafter.*;
import eclipse.content.machines.acidleachingvat.*;
import eclipse.content.machines.blastfurnace.*;
import eclipse.content.machines.crystallizer.*;
import eclipse.content.machines.electricfurnace.*;
import eclipse.content.machines.electrolyzer.*;
import eclipse.content.machines.flotationcell.*;
import eclipse.content.machines.orecrusher.*;
import eclipse.content.machines.oreprocessingcomplex.*;
import eclipse.content.machines.pressurereactor.*;
import eclipse.content.machines.solventextractionunit.*;
import eclipse.content.machines.stampmill.*;
import eclipse.content.machines.vacuumfreezer.*;
import eclipse.qol.production.*;
import eclipse.systems.*;
import eclipse.test.*;
import eclipse.test.TestGame.*;
import eclipse.ui.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.environment.*;
import org.junit.jupiter.api.*;

import static eclipse.content.materials.aluminium.Aluminium.*;
import static eclipse.content.materials.beryllium.Beryllium.*;
import static eclipse.content.materials.chromium.Chromium.*;
import static eclipse.content.materials.cobalt.Cobalt.*;
import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.gold.Gold.*;
import static eclipse.content.materials.lead.Lead.*;
import static eclipse.content.materials.molybdenum.Molybdenum.*;
import static eclipse.content.materials.nickel.Nickel.*;
import static eclipse.content.materials.nuclear.Nuclear.*;
import static eclipse.content.materials.platinum.Platinum.*;
import static eclipse.content.materials.polymers.Polymers.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static eclipse.content.materials.tungsten.Tungsten.*;
import static eclipse.test.TestGame.*;
import static mindustry.Vars.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Metals are mined as minerals and refined: every ore drops a declared mineral, the registry refuses mistakes, a mod
 * built on ECLIPSE gets the same treatment, and a game can always start refining from an empty core.
 */
class MineralsTest{

    @BeforeAll
    static void boot(){
        TestGame.boot();
    }

    @Test
    void everyOreDropsAMineralOrSomethingMinedAsItIs(){
        Seq<String> bad = new Seq<>();
        for(Block b : content.blocks()){
            if(!(b instanceof Floor || b instanceof StaticWall) || b.itemDrop == null) continue;
            if(!Minerals.allowedDrop(b.itemDrop)) bad.add(b.name + " drops " + b.itemDrop.name);
        }
        assertTrue(bad.isEmpty(), () -> bad + ": give each metal a mineral (mineral(...) in its material family), or mark it minedAsIs(...) if it holds no metal");
        assertSame(chalcocite, Blocks.oreCopper.itemDrop, "vanilla copper ore");
        assertSame(monazite, Blocks.oreThorium.itemDrop, "vanilla thorium ore");
        assertTrue(UnitTypes.mono.mineItems.contains(chalcocite) && UnitTypes.alpha.mineItems.contains(galena), "units that mined the metal can't mine the mineral");
    }

    @Test
    void crushableMineralsHaveCrushingRecipesAndChemistryOnlyOnesDoNot(){
        for(Item m : Minerals.minerals()){
            boolean crushable = Minerals.basicYield(m) > 0;
            for(Block machine : new Block[]{StampMill.stampMill, OreCrusher.oreCrusher}){
                boolean has = ((RecipeCrafter)machine).recipes.contains(r -> r.inputs.length == 1 && r.inputs[0].item == m && r.outputs.length == 1);
                assertEquals(crushable, has, () -> machine.name + (crushable ? " has no recipe for " : " crushes the chemistry-only ") + m.name);
            }
        }
    }

    @Test
    void noMachineMakesAMineral(){
        //only ores give minerals, so refining can never make metal from nothing
        Seq<String> bad = new Seq<>();
        for(Block b : content.blocks()){
            for(MachineIO job : MachineIO.jobs(b)) for(ItemStack s : job.out) if(Minerals.isMineral(s.item)) bad.add(b.name + " makes " + s.item.name);
        }
        assertTrue(bad.isEmpty(), () -> bad.toString(", "));
    }

    @Test
    void theRegistryRefusesMistakesAndARefusedOneChangesNothing(){
        int before = Minerals.minerals().size;
        assertNotNull(Minerals.problem(chalcocite, Items.copper), "chalcocite could be declared twice");
        assertNotNull(Minerals.problem(Items.copper, Items.silicon), "copper, a metal, could be declared a mineral");
        assertNotNull(Minerals.problem(Items.silicon, galena), "galena, a mineral, could be a metal");
        assertNotNull(Minerals.problem(Items.sand, Items.silicon), "sand, mined as it is, could be a mineral");
        assertNull(Minerals.problem(Items.metaglass, Items.silicon), "a fresh pair was refused");
        assertThrows(IllegalArgumentException.class, () -> Minerals.add(Items.metaglass, Items.silicon, 0), "a mineral crushing gives nothing from was accepted");
        assertEquals(before, Minerals.minerals().size, "a refused declaration changed the registry");
        assertFalse(Minerals.isMineral(Items.metaglass), "a refused declaration changed the registry");
        assertEquals(0, Minerals.basicYield(bauxite), "bauxite should be chemistry-only");
        assertSame(aluminium, Minerals.metalOf(bauxite), "bauxite's metal");
        assertSame(chalcocite, Minerals.fallbackMineral(Items.copper), "copper's fallback mineral");
    }

    @Test
    void theCodexExplainsMineralsAndTheirMetals(){
        String copper = WikiTexts.mineralFacts(Items.copper), bauxiteFacts = WikiTexts.mineralFacts(bauxite);
        assertNull(WikiTexts.mineralFacts(Items.silicon), "silicon, neither a mineral nor a refined metal, got mineral facts");
        assertTrue(copper != null && copper.contains(chalcocite.localizedName), () -> "copper's facts don't name chalcocite: " + copper);
        assertTrue(bauxiteFacts != null && bauxiteFacts.contains("chemistry"), () -> "bauxite's facts don't say it is chemistry-only: " + bauxiteFacts);
    }

    @Test
    void aDependentModsMineralsGetTheGeneratedRecipesDropsAndMining(){
        //DependentMod (see TestGame) declared zincblende for its zinc and malachite for copper, then the game loaded on
        assertTrue(Minerals.finished(), "the registry wasn't finished when the game fired ModContentLoadEvent");
        assertSame(DependentMod.zincblende, DependentMod.oreZinc.itemDrop, "the mod's zinc ore still drops the metal");
        assertTrue(UnitTypes.mono.mineItems.contains(DependentMod.zincblende), "mono doesn't mine zincblende");
        for(Block machine : new Block[]{StampMill.stampMill, OreCrusher.oreCrusher}){
            RecipeCrafter rc = (RecipeCrafter)machine;
            assertTrue(rc.recipes.contains(r -> r.inputs.length == 1 && r.inputs[0].item == DependentMod.zincblende && r.outputs[0].item == DependentMod.zinc),
                () -> machine.name + " has no zincblende recipe");
            //the second copper mineral gets a recipe of its own; chalcocite's keeps the name saves and logic pick it by
            Recipe copper = rc.recipeOf("0:" + Items.copper.name), second = rc.recipeOf("0:" + DependentMod.malachite.name);
            assertTrue(copper != null && copper.inputs[0].item == chalcocite, () -> machine.name + ": the copper recipe no longer takes chalcocite (" + copper + ")");
            assertTrue(second != null && second.inputs[0].item == DependentMod.malachite && second.outputs[0].item == Items.copper, () -> machine.name + " has no malachite recipe named by it");
        }
        String facts = WikiTexts.mineralFacts(DependentMod.zincblende);
        assertTrue(facts != null && facts.contains(DependentMod.oreZinc.localizedName) && facts.contains(DependentMod.zinc.localizedName), () -> "zincblende's Codex facts: " + facts);
        //too late: the generated content is made already
        IllegalArgumentException late = assertThrows(IllegalArgumentException.class, () -> Minerals.add(Items.metaglass, Items.silicon));
        assertTrue(late.getMessage().contains("too late"), () -> "refused for the wrong reason: " + late.getMessage());
    }

    @Test
    void aGameCanStartRefiningFromAnEmptyCoreOnEveryPlanet(){
        //campaign sectors such as Erekir's first start with nothing: the Stamp Mill is free, unlocked and shown everywhere
        Block mill = StampMill.stampMill;
        assertEquals(0, mill.requirements.length, "the Stamp Mill costs something: an empty core can't build it");
        assertTrue(mill.alwaysUnlocked, "the Stamp Mill needs research");
        for(Planet p : content.planets()){
            if(p.sectors.isEmpty() || !p.accessible || p.defaultCore == null) continue;
            assertTrue(mill.isOnPlanet(p), () -> "the Stamp Mill isn't shown on " + p.name);
        }
        assertTrue(((RecipeCrafter)mill).feedsFromCore, "the Stamp Mill doesn't take minerals from the core it touches");
        for(Item metal : new Item[]{Items.copper, Items.lead, Items.titanium, Items.thorium, Items.beryllium, Items.tungsten}){
            Item mineral = Minerals.fallbackMineral(metal);
            assertTrue(mineral != null && Minerals.basicYield(mineral) > 0, () -> metal.name + "'s ore gives nothing the Stamp Mill refines");
        }

        //a mill against a core holding only chalcocite, no power anywhere
        world(30, 30);
        Building core = place(Blocks.coreShard, 10, 10);
        core.items.clear();
        core.items.add(chalcocite, 20);
        place(mill, 12, 9);
        step(600);
        int copper = core.items.get(Items.copper);
        assertTrue(copper > 0, "no copper from the core's chalcocite");
        assertTrue(copper + core.items.get(chalcocite) <= 20, () -> "copper from nothing: " + copper + " copper, " + core.items.get(chalcocite) + " chalcocite left of 20");
    }

    @Test
    void theStampMillRefinesWithoutPowerAndTheCoreOnlyStoresMinerals(){
        world(30, 30);
        Building core = place(Blocks.coreShard, 25, 25);
        core.items.clear();
        core.items.add(chalcocite, 50);
        itemSource(9, 10, chalcocite);
        itemSource(9, 11, galena);
        place(StampMill.stampMill, 10, 10);
        Building box = place(Blocks.container, 12, 10);
        step(600);
        int copper = box.items.get(Items.copper), lead = box.items.get(Items.lead);
        assertTrue(copper > 0 && lead > 0, () -> "in 10 s without power: " + copper + " copper and " + lead + " lead");
        assertTrue(copper + lead <= 16, () -> (copper + lead) + " metal in 10 s, faster than 1.5 a second");
        assertEquals(50, core.items.get(chalcocite), "the core refined its own chalcocite");
        assertEquals(0, core.items.get(Items.copper), "the core refined its own chalcocite");
    }

    @Test
    void eachRefiningRouteGivesItsMetalPerOre(){
        //the yield ladder: flotation 1.25, smelting 1.5, leaching 2 (2.5 for titanium and beryllium), pressure leaching 3
        Object[][] routes = {
            //mineral, metal per ore, then the steps: machine, from, to
            {chalcocite, 1.25f, FlotationCell.flotationCell, chalcocite, Items.copper},
            {chalcocite, 1.5f, BlastFurnace.blastFurnace, chalcocite, Items.copper},
            {chalcocite, 2f, AcidLeachingVat.acidLeachingVat, chalcocite, copperSulfateSolution, Electrolyzer.electrolyzer, copperSulfateSolution, Items.copper},
            {chalcocite, 3f, PressureReactor.pressureReactor, chalcocite, copperSulfateSolution, Electrolyzer.electrolyzer, copperSulfateSolution, Items.copper},
            {galena, 1.25f, FlotationCell.flotationCell, galena, Items.lead},
            {galena, 1.5f, BlastFurnace.blastFurnace, galena, Items.lead},
            {galena, 2f, AcidLeachingVat.acidLeachingVat, galena, leadChlorideSolution, Crystallizer.crystallizer, leadChlorideSolution, leadChloride, Electrolyzer.electrolyzer, leadChloride, Items.lead},
            {galena, 3f, PressureReactor.pressureReactor, galena, leadChlorideSolution, Crystallizer.crystallizer, leadChlorideSolution, leadChloride, Electrolyzer.electrolyzer, leadChloride, Items.lead},
            {ilmenite, 1.25f, FlotationCell.flotationCell, ilmenite, Items.titanium},
            {ilmenite, 1.5f, ElectricFurnace.electricFurnace, ilmenite, Items.titanium},
            {ilmenite, 2.5f, AcidLeachingVat.acidLeachingVat, ilmenite, titanylSulfateSolution, Crystallizer.crystallizer, titanylSulfateSolution, titaniumDioxide,
                BlastFurnace.blastFurnace, titaniumDioxide, hotTitanium, VacuumFreezer.vacuumFreezer, hotTitanium, Items.titanium},
            {monazite, 1.25f, FlotationCell.flotationCell, monazite, Items.thorium},
            {monazite, 1.5f, ElectricFurnace.electricFurnace, monazite, Items.thorium},
            {monazite, 2f, AcidLeachingVat.acidLeachingVat, monazite, thoriumNitrateSolution, SolventExtractionUnit.solventExtractionUnit, thoriumNitrateSolution, thoriumNitrate,
                ElectricFurnace.electricFurnace, thoriumNitrate, Items.thorium},
            {beryl, 1.25f, FlotationCell.flotationCell, beryl, Items.beryllium},
            {beryl, 1.5f, ElectricFurnace.electricFurnace, beryl, Items.beryllium},
            {beryl, 2.5f, AcidLeachingVat.acidLeachingVat, beryl, berylliumSulfateSolution, Crystallizer.crystallizer, berylliumSulfateSolution, berylliumHydroxide,
                BlastFurnace.blastFurnace, berylliumHydroxide, Items.beryllium},
            {pentlandite, 1.25f, FlotationCell.flotationCell, pentlandite, nickel},
            {pentlandite, 1.5f, BlastFurnace.blastFurnace, pentlandite, nickel},
            {pentlandite, 2f, AcidLeachingVat.acidLeachingVat, pentlandite, nickelSulfateSolution, Electrolyzer.electrolyzer, nickelSulfateSolution, nickel},
            {pentlandite, 3f, PressureReactor.pressureReactor, pentlandite, nickelSulfateSolution, Electrolyzer.electrolyzer, nickelSulfateSolution, nickel},
            {cobaltite, 1.25f, FlotationCell.flotationCell, cobaltite, cobalt},
            {cobaltite, 1.5f, BlastFurnace.blastFurnace, cobaltite, cobalt},
            {cobaltite, 2f, AcidLeachingVat.acidLeachingVat, cobaltite, cobaltSulfateSolution, Electrolyzer.electrolyzer, cobaltSulfateSolution, cobalt},
            {cobaltite, 3f, PressureReactor.pressureReactor, cobaltite, cobaltSulfateSolution, Electrolyzer.electrolyzer, cobaltSulfateSolution, cobalt},
            {chromite, 1.25f, FlotationCell.flotationCell, chromite, chromium},
            {chromite, 1.5f, ElectricFurnace.electricFurnace, chromite, chromium},
            {chromite, 2f, AcidLeachingVat.acidLeachingVat, chromite, chromiumSulfateSolution, Electrolyzer.electrolyzer, chromiumSulfateSolution, chromium},
            {chromite, 3f, PressureReactor.pressureReactor, chromite, chromiumSulfateSolution, Electrolyzer.electrolyzer, chromiumSulfateSolution, chromium},
            {wolframite, 1.25f, FlotationCell.flotationCell, wolframite, Items.tungsten},
            {wolframite, 1.5f, ElectricFurnace.electricFurnace, wolframite, Items.tungsten},
            {wolframite, 2f, AcidLeachingVat.acidLeachingVat, wolframite, sodiumTungstateSolution, Crystallizer.crystallizer, sodiumTungstateSolution, tungstenTrioxide,
                ElectricFurnace.electricFurnace, tungstenTrioxide, Items.tungsten},
            {wolframite, 3f, PressureReactor.pressureReactor, wolframite, sodiumTungstateSolution, Crystallizer.crystallizer, sodiumTungstateSolution, tungstenTrioxide,
                ElectricFurnace.electricFurnace, tungstenTrioxide, Items.tungsten},
            {molybdenite, 1.25f, FlotationCell.flotationCell, molybdenite, molybdenum},
            {molybdenite, 1.5f, BlastFurnace.blastFurnace, molybdenite, molybdenum},
            {molybdenite, 2f, AcidLeachingVat.acidLeachingVat, molybdenite, sodiumMolybdateSolution, Crystallizer.crystallizer, sodiumMolybdateSolution, molybdenumTrioxide,
                ElectricFurnace.electricFurnace, molybdenumTrioxide, molybdenum},
            {molybdenite, 3f, PressureReactor.pressureReactor, molybdenite, sodiumMolybdateSolution, Crystallizer.crystallizer, sodiumMolybdateSolution, molybdenumTrioxide,
                ElectricFurnace.electricFurnace, molybdenumTrioxide, molybdenum},
            {cooperite, 1.25f, FlotationCell.flotationCell, cooperite, platinum},
        };
        for(Object[] route : routes){
            float total = 1f;
            StringBuilder path = new StringBuilder(((Item)route[0]).name);
            for(int i = 2; i < route.length; i += 3){
                RecipeCrafter m = (RecipeCrafter)route[i];
                UnlockableContent from = (UnlockableContent)route[i + 1], to = (UnlockableContent)route[i + 2];
                Recipe r = m.recipes.find(x -> amount(x, from, true) > 0f && amount(x, to, false) > 0f);
                assertNotNull(r, () -> m.name + " has no recipe from " + from.name + " to " + to.name);
                total *= amount(r, to, false) / amount(r, from, true);
                path.append(" -> ").append(m.name);
            }
            float perOre = total;
            assertEquals((float)route[1], perOre, 0.01f, () -> path + ": metal per ore");
        }
    }

    /** How much of an item or liquid one craft takes (in) or makes (out); liquids over the craft's time. */
    static float amount(Recipe r, UnlockableContent c, boolean in){
        for(ItemStack s : in ? r.inputs : r.outputs) if(s.item == c) return s.amount;
        for(LiquidStack s : in ? r.liquidInputs : r.liquidOutputs) if(s.liquid == c) return s.amount * r.time;
        return 0f;
    }

    @Test
    void theOreProcessingComplexRunsOnlyRoutesTheTeamHasLearned(){
        //each recipe mirrors a Pressure Reactor milestone recipe: 3 metal per ore (gold 1.5) at no more than half the speed
        RecipeCrafter complex = (RecipeCrafter)OreProcessingComplex.oreProcessingComplex;
        for(Recipe r : complex.recipes){
            Item ore = r.inputs[0].item;
            Recipe leach = ((RecipeCrafter)PressureReactor.pressureReactor).recipes.find(x -> x.output() == r.output());
            assertTrue(leach != null && leach.milestone != null && leach.route().equals(r.route()), () -> ore.name + ": no Pressure Reactor milestone recipe of the same route");
            assertEquals(ore == goldBearingQuartz ? 1.5f : 3f, r.outputs[0].amount / (float)r.inputs[0].amount, 0.01f, () -> ore.name + ": metal per ore");
            assertTrue(r.time / r.inputs[0].amount >= 2f * leach.time / leach.inputs[0].amount - 0.01f, () -> ore.name + ": faster than half the reactor's speed");
            assertTrue(r.learned, () -> ore.name + ": runs without being learned");
        }

        world(20, 20);
        RecipeBuild plant = (RecipeBuild)place(complex, 5, 5, 0);
        plant.recipe = complex.recipes.find(r -> r.inputs[0].item == chalcocite);
        assertTrue(plant.unlearned(), "chalcocite runs before the team has pressure-leached it");
        assertEquals(MachineStatus.Kind.unlearned, MachineStatus.of(plant).kind, () -> "status: " + MachineStatus.of(plant).text());
        RecipeBuild reactor = (RecipeBuild)place(PressureReactor.pressureReactor, 14, 14, 0);
        reactor.recipe = ((RecipeCrafter)reactor.block).recipes.find(r -> r.inputs.length > 0 && r.inputs[0].item == chalcocite);
        reactor.craft();
        assertFalse(plant.unlearned(), "still unlearned after pressure leaching chalcocite");
        plant.recipe = complex.recipes.find(r -> r.inputs[0].item == galena);
        assertTrue(plant.unlearned(), "learning chalcocite also unlocked galena");
    }

    @Test
    void theFirstAdvancedRefiningCraftReachesTheRefineryMilestone(){
        world(20, 20);
        String tag = Milestones.tag(state.rules.defaultTeam);
        RecipeBuild reactor = (RecipeBuild)place(PressureReactor.pressureReactor, 10, 10, 0);
        RecipeCrafter type = (RecipeCrafter)reactor.block;
        reactor.recipe = type.recipes.find(r -> r.outputs.length > 0 && r.outputs[0].item == polyethylene);
        reactor.craft();
        assertFalse(state.rules.tags.get(tag, "").contains("refinery"), "making polyethylene reached it");
        reactor.recipe = type.recipes.find(r -> r.inputs.length > 0 && r.inputs[0].item == chalcocite);
        reactor.craft();
        assertTrue(state.rules.tags.get(tag, "").contains("refinery"), "pressure leaching chalcocite didn't reach it");
    }
}
