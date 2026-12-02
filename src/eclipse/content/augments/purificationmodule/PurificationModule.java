package eclipse.content.augments.purificationmodule;

import eclipse.content.augments.*;
import eclipse.content.machines.advancedmoduleassembler.*;
import eclipse.content.machines.basicmoduleassembler.*;
import eclipse.defs.*;
import java.util.*;
import mindustry.content.*;

import static eclipse.content.augments.AugmentContent.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.glass.Glass.*;
import static eclipse.content.materials.platinum.Platinum.*;
import static eclipse.content.materials.polymers.Polymers.*;
import static mindustry.type.ItemStack.*;

public class PurificationModule extends ModuleFamily{
    public static AugmentModule purificationModule1, purificationModule2, purificationModule3;

    public PurificationModule(){
        text("purification-module-1", "Purification Module I",
            "The machine produces 10% more of its main product liquid (e.g. purified water, not brine).");
        text("purification-module-2", "Purification Module II",
            "The machine produces 20% more of its main product liquid (e.g. purified water, not brine).");
        text("purification-module-3", "Purification Module III",
            "The machine produces 30% more of its main product liquid (e.g. purified water, not brine).");
        wiki = """
            The machine makes more of its main product liquid (for example purified water, not the brine).
            """;
    }

    @Override
    public void create(){
        purificationModule1 = chemical("purification-module", 1, 0.3f, 360f, with(polyethylene, 10, Items.metaglass, 15, Items.silicon, 10), m -> {
            m.liquidYield = 0.10f;
            m.fit = liquidProducers;
        });
        purificationModule2 = chemical("purification-module", 2, 0.6f, 600f, with(microchip, 5, reinforcedGlass, 10, polyethylene, 10), m -> {
            m.liquidYield = 0.20f;
            m.fit = liquidProducers;
        });
        purificationModule3 = chemical("purification-module", 3, 1f, 900f, with(microchip, 10, platinum, 4, reinforcedGlass, 10), m -> {
            m.liquidYield = 0.30f;
            m.fit = liquidProducers;
        });
    }

    @Override
    public void research(Research r){
        r.after(BasicModuleAssembler.basicModuleAssembler, purificationModule1);
        r.after(AdvancedModuleAssembler.advancedModuleAssembler, purificationModule2);
        r.after(purificationModule2, purificationModule3);
    }
}
