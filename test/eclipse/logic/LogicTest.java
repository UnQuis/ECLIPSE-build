package eclipse.logic;

import arc.struct.*;
import eclipse.content.machines.*;
import eclipse.content.machines.RecipeCrafter.*;
import eclipse.content.machines.distillationcolumn.*;
import eclipse.content.machines.gearpress.*;
import eclipse.content.machines.pressurereactor.*;
import eclipse.content.materials.catalysts.*;
import eclipse.content.materials.ironoxide.*;
import eclipse.content.materials.petrochemicals.*;
import eclipse.content.turrets.orbitalweaponsplatform.*;
import eclipse.content.turrets.orbitalweaponsplatform.OrbitalPlatform.*;
import eclipse.qol.production.*;
import eclipse.systems.*;
import eclipse.test.*;
import eclipse.ui.*;
import mindustry.content.*;
import mindustry.logic.*;
import mindustry.world.*;
import org.junit.jupiter.api.*;

import static eclipse.content.materials.copper.Copper.*;
import static eclipse.test.TestGame.*;
import static mindustry.Vars.*;
import static org.junit.jupiter.api.Assertions.*;

/** ECLIPSE's logic instructions (esensor, econtrol, recipe) and vanilla sensors on ECLIPSE blocks, run by the game's executor. */
class LogicTest{

    @BeforeAll
    static void boot(){
        TestGame.boot();
    }

    /** A privileged processor (one that may control any block) running the program for this many instructions. */
    static LExecutor run(String code, int steps){
        LExecutor exec = new LExecutor();
        exec.privileged = true;
        exec.load(LAssembler.assemble(code.strip(), true));
        for(int i = 0; i < steps; i++) exec.runOnce();
        return exec;
    }

    static Object obj(LExecutor e, String name){
        LVar v = e.optionalVar(name);
        return v == null ? null : v.obj();
    }

    static double num(LExecutor e, String name){
        LVar v = e.optionalVar(name);
        return v == null ? Double.NaN : v.num();
    }

    @Test
    void theInstructionsSurviveSavingTheProgram(){
        String code = "esensor r m recipe\necontrol target p 40 35\nrecipe t @eclipse-copper-gear inputAmount 0";
        assertEquals(code, LAssembler.write(LAssembler.read(code, true)).trim());
    }

    @Test
    void esensorAndConfigReadAMachine(){
        world(60, 60);
        RecipeBuild press = (RecipeBuild)place(GearPress.gearPress, 10, 10);
        press.configure(copperGear);
        LExecutor exec = run("""
            getblock building m 10 10
            esensor r m recipe
            esensor oc m overclock
            esensor st m status
            sensor cfg m @config
            esensor nope m stored
            """, 6);
        assertSame(copperGear, obj(exec, "r"), "recipe");
        assertEquals(0, num(exec, "oc"), "overclock");
        assertEquals(MachineStatus.of(press).kind.ordinal(), num(exec, "st"), "status");
        assertSame(copperGear, obj(exec, "cfg"), "@config");
        assertNull(obj(exec, "nope"), "a Gear Press has no store, but 'esensor stored' answered");
    }

    @Test
    void theRecipeInstructionLooksUpARecipe(){
        world(10, 10);
        LExecutor exec = run("""
            recipe mach @eclipse-copper-gear machine 0
            recipe t @eclipse-copper-gear time 0
            recipe in0 @eclipse-copper-gear input 0
            recipe n0 @eclipse-copper-gear inputAmount 0
            recipe none @water machine 0
            """, 5);
        assertSame(GearPress.gearPress, obj(exec, "mach"), "machine");
        assertEquals(0.5, num(exec, "t"), 0.001, "seconds per craft");
        assertSame(Items.copper, obj(exec, "in0"), "first input");
        assertEquals(2, num(exec, "n0"), "first input amount");
        assertNull(obj(exec, "none"), "a liquid has a recipe");
    }

    @Test
    void econtrolOverclocksAMachineAndAimsTheOrbitalPlatform(){
        world(60, 60);
        RecipeBuild press = (RecipeBuild)place(GearPress.gearPress, 10, 10);
        press.configure(copperGear);
        OrbitalBuild platform = (OrbitalBuild)place(OrbitalWeaponsPlatform.orbitalPlatform, 30, 30);
        LExecutor exec = run("""
            getblock building m 10 10
            getblock building p 30 30
            econtrol overclock m 2 0
            econtrol target p 40 35
            esensor tx p targetX
            """, 5);
        assertEquals(2, press.level, "overclock");
        assertSame(copperGear, press.fixed.output(), "econtrol overclock lost the recipe");
        Tile aimed = world.tile(platform.target);
        assertTrue(aimed != null && aimed.x == 40 && aimed.y == 35, "the platform's target");
        assertEquals(40, num(exec, "tx"), "targetX");
    }

    @Test
    void econtrolOnlyWorksOnBlocksLinkedToTheProcessor(){
        world(30, 30);
        RecipeBuild press = (RecipeBuild)place(GearPress.gearPress, 10, 10);
        press.configure(copperGear);
        LExecutor plain = new LExecutor(); //not privileged, no links
        plain.load(LAssembler.assemble("econtrol overclock m 3 0", false));
        plain.optionalVar("m").setobj(press);
        plain.runOnce();
        assertEquals(0, press.level, "an unlinked processor changed the overclock");
    }

    @Test
    void esensorReadsFiltersSpentCatalystAndVentedGas(){
        world(60, 60);
        RecipeBuild reactor = (RecipeBuild)place(PressureReactor.pressureReactor, 20, 10);
        reactor.recipe = ((RecipeCrafter)reactor.block).recipes.find(r -> r.filter == IronOxide.ironOxide);
        reactor.items.add(IronOxide.ironOxide, 1);
        reactor.items.add(SpentCatalysts.spentPlatinum, 3);
        reactor.filterUses = 10;
        RecipeBuild column = (RecipeBuild)place(DistillationColumn.distillationColumn, 40, 10);
        column.leaking = Petrochemicals.hydrogenSulfide;
        LExecutor exec = run("""
            getblock building a 20 10
            getblock building c 40 10
            esensor f a filter
            esensor s a spent
            esensor g c leaking
            esensor none a leaking
            """, 6);
        assertEquals(reactor.recipe.craftsPerFilter - 10, num(exec, "f"), "crafts left on the filter");
        assertEquals(3, num(exec, "s"), "spent catalyst waiting");
        assertSame(Petrochemicals.hydrogenSulfide, obj(exec, "g"), "the gas being vented");
        assertNull(obj(exec, "none"), "a machine venting nothing answered 'leaking'");
    }

    @Test
    void everyProgramInTheGuidesParses(){
        //what the Codex copies when a code block is tapped; an unknown instruction would show as invalid in the game
        Seq<String> bad = new Seq<>();
        int logicExamples = 0;
        for(WikiTexts.Guide g : WikiTexts.guides()){
            Seq<String> parts = GuideChapters.splitCode(g.text);
            if(parts.size % 2 == 0) bad.add(g.id + ": a code block is never closed");
            for(int i = 1; i < parts.size; i += 2){ //the even entries are the text around the code
                String program = parts.get(i);
                if(g.id.equals("logic")) logicExamples++;
                for(LStatement st : LAssembler.read(program, false)) if(st instanceof LStatements.InvalidStatement) bad.add(g.id + ": " + program.split("\n")[0] + "...");
            }
        }
        assertTrue(bad.isEmpty(), () -> "invalid: " + bad);
        assertTrue(logicExamples >= 5, "the Logic guide has fewer than its five examples");
    }
}
