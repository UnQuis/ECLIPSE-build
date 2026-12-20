package eclipse.content.support;

import arc.util.io.*;
import eclipse.content.support.worldengine.*;
import eclipse.content.support.worldengine.WorldEngine.*;
import eclipse.test.*;
import mindustry.content.*;
import mindustry.gen.*;
import mindustry.type.*;
import org.junit.jupiter.api.*;

import java.io.*;
import java.util.*;

import static eclipse.content.materials.aetherite.Aetherite.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static eclipse.test.TestGame.*;
import static org.junit.jupiter.api.Assertions.*;

/** The World Engine: built stage by stage, then a generator with a store, an uplink bonus and an overdrive field. */
class WorldEngineTest{

    @BeforeAll
    static void boot(){
        TestGame.boot();
    }

    static WorldEngine type(){
        return (WorldEngine)WorldEngineDefinition.worldEngine;
    }

    /** Delivers every stage's materials. */
    static void complete(EngineBuild engine){
        for(WorldEngine.Stage s : type().stages){
            for(ItemStack st : s.items) engine.handleStack(st.item, st.amount, null);
            for(LiquidStack ls : s.liquids) engine.handleLiquid(engine, ls.liquid, ls.amount);
        }
    }

    @Test
    void itTakesOnlyTheCurrentStagesMaterialsAndComesOnlineWhenComplete(){
        world(60, 60);
        EngineBuild engine = (EngineBuild)place(type(), 20, 20);
        assertFalse(engine.acceptItem(engine, superconductor) || engine.acceptItem(engine, Items.copper), "accepted a later stage's material or copper");
        assertTrue(engine.acceptItem(engine, superalloyFrame), "refused a first-stage material");
        complete(engine);
        assertTrue(engine.complete(), () -> "not complete after every stage (stage " + engine.stage + ")");
        assertFalse(engine.acceptItem(engine, superalloyFrame), "still takes materials when complete");
        step(60);
        assertTrue(engine.productionEfficiency >= 1f, "not generating once online");
    }

    @Test
    void itsStoreFillsFromSparePowerAndCoversAShortage(){
        world(80, 60);
        EngineBuild alone = (EngineBuild)place(type(), 20, 20);
        complete(alone);
        EngineBuild drained = (EngineBuild)place(type(), 50, 20);
        complete(drained);
        drained.stored = type().storeCapacity;
        place(Blocks.powerVoid, 54, 20); //wants far more than one engine makes
        step(60 * 24);
        assertTrue(alone.stored >= type().storeCapacity - 1f, "an engine with nothing to power didn't fill its store");
        assertTrue(drained.stored <= 1f, "the store wasn't used in the shortage");
    }

    @Test
    void theLeadEngineAddsAShareOfTheTeamsOtherGeneration(){
        world(80, 60);
        EngineBuild lead = (EngineBuild)place(type(), 20, 20), second = (EngineBuild)place(type(), 50, 20);
        complete(lead);
        complete(second);
        itemSource(9, 40, Items.coal);
        Building generator = place(Blocks.combustionGenerator, 10, 40);
        step(60 * 5);
        float others = generator.getPowerProduction();
        assertTrue(others > 0f, "the other generator isn't running");
        assertEquals(others * type().generationBonus, lead.bonus, Math.max(1f, others * 0.05f), "the lead engine's bonus");
        assertEquals(0f, second.bonus, "a second engine also gave the bonus");
    }

    @Test
    void itsOverdriveFieldSpeedsUpBuildingsNearby(){
        world(60, 60);
        EngineBuild engine = (EngineBuild)place(type(), 20, 20);
        complete(engine);
        Building near = place(Blocks.router, 20, 16);
        step(60 * 5);
        assertEquals(type().overdriveSpeed, near.timeScale(), 0.01f, "a nearby router's speed");
    }

    @Test
    void aCompletedEngineSavedBeforeTheConfinementStageStaysOnline() throws IOException{
        //revision 1 had five stages of five and no store
        world(60, 60);
        EngineBuild engine = (EngineBuild)place(type(), 20, 20);
        complete(engine);
        byte[] all = bytes(engine);
        byte[] old = Arrays.copyOf(all, all.length - 4); //no store
        old[old.length - engine.delivered.length * 4 - 2] = 5; //the stage, written before the delivered count and amounts
        EngineBuild loaded = (EngineBuild)place(type(), 40, 40);
        loaded.read(new Reads(new DataInputStream(new ByteArrayInputStream(old))), (byte)1);
        assertEquals(type().stages.length, loaded.stage, "the stage it loaded at");
    }

    @Test
    void aSaveFromBeforeTheChemistryStageChangedKeepsTheEpoxyAndAcidDelivered() throws IOException{
        //the Chemistry stage took polyethylene, epoxy, rubber and acid; now PVC, gold and palladium replace three of them
        world(60, 60);
        EngineBuild mid = (EngineBuild)place(type(), 20, 20);
        mid.stage = 2;
        Arrays.fill(mid.delivered, 0f);
        mid.delivered[0] = 500f; //polyethylene
        mid.delivered[1] = 300f; //epoxy resin
        mid.delivered[2] = 200f; //synthetic rubber
        mid.delivered[3] = 1000f; //sulfuric acid
        EngineBuild loaded = (EngineBuild)place(type(), 40, 40);
        loaded.read(new Reads(new DataInputStream(new ByteArrayInputStream(bytes(mid)))), (byte)2);
        float[] d = loaded.delivered;
        assertEquals(2, loaded.stage, "the stage it loaded at");
        assertTrue(d[0] == 0f && d[2] == 0f && d[3] == 0f, () -> "old polyethylene or rubber still counts: " + Arrays.toString(d));
        assertEquals(300f, d[1], "epoxy delivered");
        assertEquals(1000f, d[type().stages[2].items.length], "sulfuric acid delivered");
    }

    static byte[] bytes(EngineBuild engine){
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        engine.write(new Writes(new DataOutputStream(out)));
        return out.toByteArray();
    }
}
