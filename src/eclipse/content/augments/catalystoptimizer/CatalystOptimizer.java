package eclipse.content.augments.catalystoptimizer;

import eclipse.content.augments.*;
import eclipse.content.machines.advancedmoduleassembler.*;
import eclipse.content.machines.basicmoduleassembler.*;
import eclipse.defs.*;
import java.util.*;
import mindustry.content.*;

import static eclipse.content.augments.AugmentContent.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.platinum.Platinum.*;
import static eclipse.content.materials.polymers.Polymers.*;
import static mindustry.type.ItemStack.*;

public class CatalystOptimizer extends ModuleFamily{
    public static AugmentModule catalystOptimizer1, catalystOptimizer2;

    public CatalystOptimizer(){
        text("catalyst-optimizer-1", "Catalyst Optimizer I",
            "Catalysts in the attached reactor last 50% longer.");
        text("catalyst-optimizer-2", "Catalyst Optimizer II",
            "Catalysts in the attached reactor last twice as long.");
        wiki = """
            Catalysts in the attached reactor last more crafts.
            """;
    }

    @Override
    public void create(){
        catalystOptimizer1 = chemical("catalyst-optimizer", 1, 0.2f, 360f, with(platinum, 3, Items.silicon, 15, polyethylene, 10), m -> {
            m.catalystLife = 0.5f;
            m.fit = catalytic;
        });
        catalystOptimizer2 = chemical("catalyst-optimizer", 2, 0.4f, 600f, with(microchip, 6, platinum, 6, highPuritySilicon, 5), m -> {
            m.catalystLife = 1f;
            m.fit = catalytic;
        });
    }

    @Override
    public void research(Research r){
        r.after(BasicModuleAssembler.basicModuleAssembler, catalystOptimizer1);
        r.after(AdvancedModuleAssembler.advancedModuleAssembler, catalystOptimizer2);
    }
}
