package eclipse.content.augments.poweroptimizer;

import eclipse.content.augments.*;
import eclipse.content.augments.AugmentModule.*;
import eclipse.content.machines.advancedmoduleassembler.*;
import eclipse.content.machines.aetheritemoduleforge.*;
import eclipse.content.machines.basicmoduleassembler.*;
import eclipse.content.machines.experimentalaugmentationfacility.*;
import eclipse.defs.*;
import java.util.*;
import mindustry.content.*;
import mindustry.type.*;

import static eclipse.content.augments.AugmentContent.*;
import static eclipse.content.materials.aetherite.Aetherite.*;
import static eclipse.content.materials.aluminium.Aluminium.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.lithium.Lithium.*;
import static eclipse.content.materials.platinum.Platinum.*;
import static eclipse.content.materials.vanadium.Vanadium.*;
import static mindustry.type.ItemStack.*;

public class PowerOptimizer extends ModuleFamily{
    public static AugmentModule powerOptimizer1, powerOptimizer2, powerOptimizer3, powerOptimizer5, powerOptimizer4;

    public PowerOptimizer(){
        text("power-optimizer-1", "Power Optimizer I",
            "Cuts the attached machine's power draw by 10%.");
        text("power-optimizer-2", "Power Optimizer II",
            "Cuts the attached machine's power draw by 20%.");
        text("power-optimizer-3", "Power Optimizer III",
            "Cuts the attached machine's power draw by 30%.");
        text("power-optimizer-5", "Power Optimizer V",
            "Aetherite-powered. Cuts the machine's power draw by 50%, the maximum.");
        text("power-optimizer-4", "Power Optimizer IV",
            "Experimental. Cuts the machine's power draw by 40%.");
        wiki = """
            Refunds part of the machine's power draw to its grid. The coupler must be on the same power grid as the machine. Great on smelters and electrolysis.
            """;
    }

    @Override
    public void create(){
        powerOptimizer1 = optimizer(1, 0.10f, 360f, with(Items.silicon, 15, Items.metaglass, 10, Items.lead, 20));
        powerOptimizer2 = optimizer(2, 0.20f, 600f, with(microchip, 5, lithium, 10, aluminium, 10));
        powerOptimizer3 = optimizer(3, 0.30f, 900f, with(microchip, 10, platinum, 5, vanadium, 10));
        powerOptimizer5 = module("power-optimizer-5", ModuleCategory.energy, 5, 0f, 1200f, with(aetherite, 15, Items.phaseFabric, 10, platinum, 10),
            m -> { m.powerReduction = 0.5f; m.fit = powered; });
        powerOptimizer4 = module("power-optimizer-4", ModuleCategory.energy, 4, 0f, 1200f, with(microchip, 20, Items.phaseFabric, 10, platinum, 10),
            m -> { m.powerReduction = 0.4f; m.fit = powered; });
    }

    @Override
    public void research(Research r){
        r.after(BasicModuleAssembler.basicModuleAssembler, powerOptimizer1);
        r.after(AdvancedModuleAssembler.advancedModuleAssembler, powerOptimizer2);
        r.after(powerOptimizer2, powerOptimizer3);
        r.after(AetheriteModuleForge.aetheriteForge, powerOptimizer5);
        r.after(ExperimentalAugmentationFacility.experimentalFacility, powerOptimizer4);
    }

    static AugmentModule optimizer(int t, float reduction, float time, ItemStack[] inputs){
        return new AugmentModule("power-optimizer-" + t, ModuleCategory.energy){{
            tier = t;
            powerReduction = reduction;
            fit = powered;
            craftTime = time;
            recipe = inputs;
            cost = 1f + t;
        }};
    }
}
