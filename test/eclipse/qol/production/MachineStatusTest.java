package eclipse.qol.production;

import eclipse.content.machines.blastfurnace.*;
import eclipse.content.machines.gearpress.*;
import eclipse.content.machines.watertreatmentplant.*;
import eclipse.content.materials.superalloy.*;
import eclipse.qol.production.MachineStatus.*;
import eclipse.test.*;
import mindustry.content.*;
import mindustry.gen.*;
import org.junit.jupiter.api.*;

import static eclipse.content.materials.chromium.Chromium.*;
import static eclipse.content.materials.cobalt.Cobalt.*;
import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.nickel.Nickel.*;
import static eclipse.test.TestGame.*;
import static org.junit.jupiter.api.Assertions.*;

/** The status bar names the real reason a machine stopped. */
class MachineStatusTest{

    @BeforeAll
    static void boot(){
        TestGame.boot();
    }

    @Test
    void outputsWithNowhereToGoAreReportedAsFull(){
        world(20, 20);
        Building plant = place(WaterTreatmentPlant.waterTreatmentPlant, 10, 10);
        liquidSource(9, 10, Liquids.water);
        place(Blocks.powerSource, 9, 11);
        step(60 * 20);
        Status status = MachineStatus.of(plant);
        assertEquals(Kind.outputFull, status.kind, status::text);
        assertNotNull(status.content, "which output is full");
    }

    @Test
    void aMissingInputIsNamed(){
        world(20, 20);
        Building plant = place(WaterTreatmentPlant.waterTreatmentPlant, 10, 10);
        place(Blocks.powerSource, 9, 11);
        step(120);
        Status status = MachineStatus.of(plant);
        assertEquals(Kind.missing, status.kind, status::text);
        assertSame(Liquids.water, status.content, "what is missing");
    }

    @Test
    void aMachineWithoutAHeaterSaysItHasNoHeat(){
        world(20, 20);
        Building furnace = place(BlastFurnace.blastFurnace, 10, 10);
        furnace.configure(Superalloy.hotSuperalloy);
        furnace.items.add(nickel, 10);
        furnace.items.add(chromium, 10);
        furnace.items.add(cobalt, 10);
        place(Blocks.powerSource, 8, 10);
        step(120);
        assertEquals(Kind.noHeat, MachineStatus.of(furnace).kind, MachineStatus.of(furnace)::text);
    }

    @Test
    void aFedAndEmptiedMachineIsWorking(){
        world(20, 20);
        Building press = place(GearPress.gearPress, 10, 10);
        press.configure(copperGear);
        itemSource(9, 10, Items.copper);
        place(Blocks.powerSource, 9, 11);
        place(Blocks.itemVoid, 12, 10);
        step(120);
        assertEquals(Kind.working, MachineStatus.of(press).kind, MachineStatus.of(press)::text);
    }
}
