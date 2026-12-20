package eclipse.qol.production;

import arc.struct.*;
import eclipse.content.machines.*;
import eclipse.content.machines.assembler.*;
import eclipse.content.machines.blastfurnace.*;
import eclipse.content.machines.extruder.*;
import eclipse.content.machines.metalpress.*;
import eclipse.content.machines.vacuumfreezer.*;
import eclipse.content.materials.electronics.*;
import eclipse.content.materials.superalloy.*;
import eclipse.test.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.gen.*;
import mindustry.world.*;
import org.junit.jupiter.api.*;

import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static eclipse.test.TestGame.*;
import static mindustry.Vars.*;
import static org.junit.jupiter.api.Assertions.*;

/** Recipe chains, rates and machine counts, as the Codex, the calculator and the placement hints show them. */
class RecipeTreeTest{

    @BeforeAll
    static void boot(){
        TestGame.boot();
    }

    @Test
    void aControlUnitsChainGoesDownToTheOre(){
        world(20, 20);
        RecipeTree.Step unit = RecipeTree.plan(Electronics.controlUnit, 1f);
        ObjectFloatMap<UnlockableContent> raw = RecipeTree.totals(unit);
        ObjectFloatMap<Block> machines = RecipeTree.machines(unit);
        assertTrue(raw.containsKey(Items.copper) || raw.containsKey(chalcocite), () -> "no raw copper or chalcocite in " + raw);
        assertTrue(machines.containsKey(Extruder.extruder), "the chain skips the Extruder");
        assertTrue(machines.containsKey(Assembler.assembler), "the chain skips the Assembler");
        RecipeTree.Step alloy = RecipeTree.plan(Superalloy.superalloy, 1f);
        assertSame(VacuumFreezer.vacuumFreezer, alloy.source.io.block, "what makes superalloy");
        assertSame(BlastFurnace.blastFurnace, alloy.inputs.first().source.io.block, "what makes hot superalloy");
    }

    @Test
    void theCalculatorCountsPowerAndTier(){
        //2 copper gears a second: one Gear Press at tier I, 30 power/s
        world(20, 20);
        RecipeTree.Step plan = RecipeTree.plan(copperGear, 2f);
        assertEquals(30f, RecipeTree.power(plan) * 60f, 0.5f, "power per second");
        assertEquals(1, RecipeTree.maxTier(plan), "highest tier");
    }

    @Test
    void thePlacementRatioComesFromBothRecipes(){
        //an Assembler on rotors takes 3 titanium plates/s; a Metal Press makes 1.2/s: 2.5 presses per assembler
        ObjectFloatMap<UnlockableContent> pressIn = new ObjectFloatMap<>(), pressOut = new ObjectFloatMap<>(), asmIn = new ObjectFloatMap<>(), asmOut = new ObjectFloatMap<>();
        Rates.base(MetalPress.metalPress, MachineIO.of(MetalPress.metalPress, ((RecipeCrafter)MetalPress.metalPress).recipeFor(titaniumPlate)), pressIn, pressOut);
        Rates.base(Assembler.assembler, MachineIO.of(Assembler.assembler, ((RecipeCrafter)Assembler.assembler).recipeFor(rotor)), asmIn, asmOut);
        assertEquals(2.5f, asmIn.get(titaniumPlate, 0f) / pressOut.get(titaniumPlate, 1f), 0.01f, "presses per assembler");
    }

    @Test
    void rawMaterialsFollowTheMap(){
        //copper ore on sand only: graphite and silicon come from Serpulo's machines, and titanium (no ore) from a process
        world(30, 30);
        for(int x = 0; x < 30; x++) for(int y = 0; y < 30; y++){
            world.tile(x, y).setFloor((mindustry.world.blocks.environment.Floor)Blocks.sand);
            if(x < 5) world.tile(x, y).setOverlay(Blocks.oreCopper);
        }
        assertTrue(RecipeTree.raw(chalcocite) && RecipeTree.raw(Items.sand), "chalcocite or sand, mined here, isn't raw");
        assertFalse(RecipeTree.raw(Items.copper), "copper counts as raw, but drills mine chalcocite");
        assertSame(Blocks.graphitePress, source(Items.graphite), "what makes graphite");
        assertSame(Blocks.siliconSmelter, source(Items.silicon), "what makes silicon");
        assertFalse(RecipeTree.raw(Items.titanium), "titanium is raw on a map without titanium ore");

        //a block banned or unbanned in place (the editor, a playtest) is seen at once
        state.rules.bannedBlocks.add(Blocks.graphitePress);
        assertNotSame(Blocks.graphitePress, source(Items.graphite), "a banned Graphite Press is still named");
        state.rules.bannedBlocks.remove(Blocks.graphitePress);
        assertSame(Blocks.graphitePress, source(Items.graphite), "the press isn't named again after unbanning");
    }

    static Block source(mindustry.type.Item item){
        RecipeTree.Source s = RecipeTree.sourceOf(item);
        return s == null ? null : s.io.block;
    }

    @Test
    void generatorsReadAsMachinesThatBurnFuel(){
        MachineIO combustion = MachineIO.of(Blocks.combustionGenerator, null), steam = MachineIO.of(Blocks.steamGenerator, null);
        assertTrue(combustion.itemFuel.get(Items.coal) && !combustion.itemFuel.get(Items.copper), "combustion generator: coal is fuel, copper isn't");
        assertTrue(steam.itemFuel != null && steam.liqIn.contains(s -> s.liquid == Liquids.water), "steam generator: fuel and water");
        assertEquals(2f, combustion.seconds, 0.01f, "seconds per coal");

        world(20, 20);
        itemSource(9, 10, Items.coal);
        Building burner = place(Blocks.combustionGenerator, 10, 10);
        step(120);
        ObjectFloatMap<UnlockableContent> in = new ObjectFloatMap<>(), out = new ObjectFloatMap<>();
        Rates.of(burner, in, out);
        assertEquals(0.5f, in.get(Items.coal, 0f), 0.01f, "coal a running generator burns per second");
    }
}
