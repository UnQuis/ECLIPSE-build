package eclipse.content.machines;

import arc.util.io.*;
import eclipse.content.augments.*;
import eclipse.content.machines.RecipeCrafter.*;
import eclipse.content.machines.basicmoduleassembler.*;
import eclipse.content.machines.chemicalreactor.*;
import eclipse.content.machines.circuitassembler.*;
import eclipse.content.machines.combinedcycleturbine.*;
import eclipse.content.machines.gearpress.*;
import eclipse.qol.production.*;
import eclipse.systems.*;
import eclipse.test.*;
import mindustry.content.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.world.*;
import org.junit.jupiter.api.*;

import java.io.*;

import static eclipse.content.materials.acids.Acids.*;
import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.polymers.Polymers.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static eclipse.test.TestGame.*;
import static mindustry.Vars.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Universal machines (RecipeCrafter): power tiers stop an underpowered machine instead of slowing it, overclocking
 * trades power for speed, a recipe change never jams it, and the recipe survives copies, old configs and saves.
 * Most tests use the Gear Press: copper gears are a tier I recipe, titanium gears tier II.
 */
class RecipeCrafterTest{

    @BeforeAll
    static void boot(){
        TestGame.boot();
    }

    /** A Gear Press at (10, y) set to a recipe, its input from the south and a container east; power from the west. */
    record Lane(RecipeBuild press, Building box){
        int made(Item item){
            return box.items.get(item) + press.items.get(item);
        }
    }

    /** On a power source, or (onGenerator) on one Combustion Generator: 60 power/s, enough for tier I at normal speed only. */
    static Lane lane(int y, Item recipe, int overclock, Item input, boolean onGenerator){
        RecipeBuild press = (RecipeBuild)place(GearPress.gearPress, 10, y);
        press.configure(RecipeCrafter.configOf(((RecipeCrafter)press.block).recipeFor(recipe), overclock));
        itemSource(10, y - 1, input);
        Building box = place(Blocks.container, 12, y);
        if(onGenerator){
            place(Blocks.combustionGenerator, 9, y);
            itemSource(8, y, Items.coal);
        }else{
            place(Blocks.powerSource, 9, y);
        }
        return new Lane(press, box);
    }

    @Test
    void aTierOneRecipeRunsOnSixtyPowerPerSecond(){
        world(30, 20);
        Lane lane = lane(5, copperGear, 0, Items.copper, true);
        step(60 * 30);
        assertTrue(lane.made(copperGear) >= 20, () -> "made only " + lane.made(copperGear) + " copper gears in 30 s");
    }

    @Test
    void tooLittlePowerStopsATierTwoRecipeInsteadOfSlowingIt(){
        world(30, 20);
        Lane lane = lane(5, titaniumGear, 0, Items.titanium, true);
        step(60 * 30);
        assertEquals(0, lane.made(titaniumGear), "titanium gears made on 60 power/s");
        assertEquals(MachineStatus.Kind.underpowered, MachineStatus.of(lane.press).kind, "status");
    }

    @Test
    void overclockingDoublesTheSpeedForMorePower(){
        world(30, 30);
        Lane normal = lane(5, copperGear, 0, Items.copper, false), fast = lane(10, copperGear, 1, Items.copper, false);
        Lane starved = lane(15, copperGear, 1, Items.copper, true);
        step(60 * 30);
        float ratio = (float)fast.made(copperGear) / normal.made(copperGear);
        assertEquals(2f, ratio, 0.25f, () -> "overclock I made " + fast.made(copperGear) + " gears against " + normal.made(copperGear));
        assertEquals(0, starved.made(copperGear), "overclock I ran on the 60 power/s that only covers normal speed");
    }

    @Test
    void itemsLeftFromTheOldRecipeLeaveTheMachine(){
        world(30, 20);
        Lane lane = lane(5, copperGear, 0, Items.copper, false);
        lane.press.items.add(Items.titanium, 6);
        step(60 * 10);
        assertEquals(0, lane.press.items.get(Items.titanium), "titanium still inside");
        assertEquals(6, lane.box.items.get(Items.titanium), "titanium dumped into the container");
        assertTrue(lane.made(copperGear) > 0, "no copper gears after the leftovers left");
    }

    /** A Circuit Assembler making circuit boards: five parts, hydrochloric acid in, acidic waste out with nowhere to go. */
    static RecipeBuild boardAssembler(){
        RecipeBuild circuits = (RecipeBuild)place(CircuitAssembler.circuitAssembler, 10, 10);
        circuits.configure(circuitBoard);
        Item[] parts = {copperFoil, polyethylene, resistor, capacitor, transistor};
        int[][] at = {{9, 8}, {10, 8}, {11, 8}, {8, 9}, {8, 10}};
        for(int i = 0; i < parts.length; i++) itemSource(at[i][0], at[i][1], parts[i]);
        liquidSource(8, 11, hydrochloricAcid);
        place(Blocks.powerSource, 12, 9);
        return circuits;
    }

    @Test
    void aFullWasteOutputStopsTheMachine(){
        world(30, 30);
        RecipeBuild circuits = boardAssembler();
        Building boards = place(Blocks.container, 12, 10);
        step(60 * 30);
        MachineStatus.Status status = MachineStatus.of(circuits);
        assertTrue(boards.items.get(circuitBoard) > 0, "no circuit boards before the waste filled up");
        assertEquals(MachineStatus.Kind.outputFull, status.kind, () -> "status: " + status.text());
        assertSame(acidicWaste, status.content, "what is full");
    }

    @Test
    void overclockingTakesLiquidsFasterSoEachCraftCostsTheSame(){
        world(30, 30);
        RecipeBuild circuits = boardAssembler();
        circuits.configure(RecipeCrafter.configOf(circuits.recipe, 1));
        assertEquals(circuits.recipe.liquidInputs[0].amount * 2f, circuits.liquidInputs[0].amount, 0.0001f, "acid per tick at overclock I");
    }

    @Test
    void aCopiedConfigCarriesTheRecipeAndOverclock(){
        world(30, 30);
        Lane original = lane(5, copperGear, 1, Items.copper, false);
        RecipeBuild copy = (RecipeBuild)place(GearPress.gearPress, 20, 20);
        copy.configure(original.press.config());
        assertSame(copperGear, copy.recipe.output(), "recipe");
        assertEquals(1, copy.overclock, "overclock");
    }

    @Test
    void tappingAMachineAgainKeepsItsChoice(){
        //a phone closes a machine's menu by tapping it again: that must not clear the recipe or the module
        world(30, 30);
        RecipeBuild press = lane(5, copperGear, 0, Items.copper, false).press;
        press.onConfigureBuildTapped(press);
        assertNotNull(press.recipe, "the gear press lost its recipe");

        ModuleAssembler.AssemblerBuild assembler = (ModuleAssembler.AssemblerBuild)place(BasicModuleAssembler.basicModuleAssembler, 20, 20);
        AugmentModule module = ((ModuleAssembler)assembler.block).modules().first();
        assembler.configure(module);
        assembler.onConfigureBuildTapped(assembler);
        assertSame(module, assembler.selected, "the module assembler's module");
    }

    @Test
    void numberConfigsFromOldSchematicsStillLoad(){
        //ECLIPSE 1.0.1 and earlier stored the recipe's list position (from 1) with the overclock in the bits above it
        world(30, 30);
        RecipeBuild press = (RecipeBuild)place(GearPress.gearPress, 10, 10);
        RecipeCrafter gears = (RecipeCrafter)press.block;
        press.configure((2 << 8) | (gears.recipes.indexOf(gears.recipeFor(titaniumGear)) + 1));
        assertSame(titaniumGear, press.recipe.output(), "recipe");
        assertEquals(2, press.overclock, "overclock");
    }

    @Test
    void theRecipeAndOverclockSurviveSaving() throws IOException{
        world(30, 30);
        RecipeBuild saved = lane(5, copperGear, 1, Items.copper, false).press;
        RecipeBuild loaded = (RecipeBuild)place(GearPress.gearPress, 20, 20);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        saved.write(new Writes(new DataOutputStream(bytes)));
        loaded.read(new Reads(new DataInputStream(new ByteArrayInputStream(bytes.toByteArray()))), saved.version());
        assertSame(copperGear, loaded.recipe.output(), "recipe");
        assertEquals(1, loaded.overclock, "overclock");
    }

    @Test
    void aPastedRecipeThatMovedClearsTheMachineAndNamesWhereItWent(){
        world(10, 10);
        RecipeCrafter reactor = (RecipeCrafter)ChemicalReactorDefinition.chemicalReactor;
        RecipeBuild b = (RecipeBuild)place(reactor, 4, 4);
        reactor.moved(Items.sporePod, CombinedCycleTurbineDefinition.combinedCycleTurbine.name);
        try{
            b.configure("0:" + Items.sporePod.name);
            MachineStatus.Status status = MachineStatus.of(b);
            assertNull(b.fixed, "a recipe was chosen");
            assertEquals(MachineStatus.Kind.moved, status.kind, () -> "status: " + status.text());
            assertSame(CombinedCycleTurbineDefinition.combinedCycleTurbine, status.block, "where the recipe went");
            b.configure(RecipeCrafter.configOf(reactor.recipes.first(), 0));
            assertNotEquals(MachineStatus.Kind.moved, MachineStatus.of(b).kind, "the hint stayed after picking a recipe");
        }finally{
            reactor.movedRecipes.remove(Items.sporePod.name);
        }
    }

    @Test
    void erekirRecipesAreOfferedOnErekirOnly(){
        world(10, 10);
        Recipe erekir = null;
        for(Block b : content.blocks()) if(erekir == null && b instanceof RecipeCrafter rc) erekir = rc.recipes.find(r -> r.erekir);
        assertNotNull(erekir, "no recipe is tagged erekir");
        state.rules.planet = Planets.serpulo;
        assertFalse(erekir.onThisPlanet(), "offered on Serpulo");
        state.rules.planet = Planets.erekir;
        assertTrue(erekir.onThisPlanet(), "hidden on Erekir");
    }
}
