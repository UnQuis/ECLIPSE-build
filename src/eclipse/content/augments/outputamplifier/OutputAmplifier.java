package eclipse.content.augments.outputamplifier;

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
import static eclipse.content.materials.platinum.Platinum.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static eclipse.content.materials.surgesuperalloy.SurgeSuperalloy.*;
import static mindustry.type.ItemStack.*;

public class OutputAmplifier extends ModuleFamily{
    public static AugmentModule outputAmplifier1, outputAmplifier2, outputAmplifier3, outputAmplifier5, outputAmplifier4;

    public OutputAmplifier(){
        text("output-amplifier-1", "Output Amplifier I",
            "The machine produces 10% more per cycle, but runs 10% slower. Saves material rather than time.\nCannot be combined with a Precision Fabricator on the same machine.");
        text("output-amplifier-2", "Output Amplifier II",
            "The machine produces 20% more per cycle, but runs 15% slower.\nCannot be combined with a Precision Fabricator on the same machine.");
        text("output-amplifier-3", "Output Amplifier III",
            "The machine produces 30% more per cycle, but runs 20% slower.\nCannot be combined with a Precision Fabricator on the same machine.");
        text("output-amplifier-5", "Output Amplifier V",
            "Aetherite-powered. 50% more output per cycle for only 10% less speed. Cannot be combined with a Precision Fabricator.");
        text("output-amplifier-4", "Output Amplifier IV",
            "Experimental. 40% more output per cycle; the machine runs 20% slower.\nCannot be combined with other efficiency modules.");
        wiki = """
            More output per production cycle, at the cost of some speed. It saves input material rather than time.
            It cannot share a machine with a Precision Fabricator.
            """;
    }

    @Override
    public void create(){
        outputAmplifier1 = amplifier(1, 0.10f, 0.10f, 0.3f, 360f, with(Items.silicon, 20, Items.titanium, 15, Items.graphite, 15));
        outputAmplifier2 = amplifier(2, 0.20f, 0.15f, 0.6f, 600f, with(microchip, 8, superalloy, 5, aluminium, 10));
        outputAmplifier3 = amplifier(3, 0.30f, 0.20f, 1f, 900f, with(microchip, 12, surgeSuperalloy, 3, platinum, 5));
        outputAmplifier5 = module("output-amplifier-5", ModuleCategory.production, 5, 1.5f, 1200f, with(aetherite, 15, Items.phaseFabric, 10, platinum, 8),
            m -> { m.yieldBonus = 0.5f; m.speedPenalty = 0.1f; m.exclusiveGroup = "efficiency"; m.fit = itemProducers; });
        outputAmplifier4 = module("output-amplifier-4", ModuleCategory.production, 4, 1.5f, 1200f, with(microchip, 20, Items.phaseFabric, 10, platinum, 8),
            m -> { m.yieldBonus = 0.4f; m.speedPenalty = 0.2f; m.exclusiveGroup = "efficiency"; m.fit = itemProducers; });
    }

    @Override
    public void research(Research r){
        r.after(BasicModuleAssembler.basicModuleAssembler, outputAmplifier1);
        r.after(AdvancedModuleAssembler.advancedModuleAssembler, outputAmplifier2);
        r.after(outputAmplifier2, outputAmplifier3);
        r.after(AetheriteModuleForge.aetheriteForge, outputAmplifier5);
        r.after(ExperimentalAugmentationFacility.experimentalFacility, outputAmplifier4);
    }

    static AugmentModule amplifier(int t, float yield, float slowdown, float flatCost, float time, ItemStack[] inputs){
        return new AugmentModule("output-amplifier-" + t, ModuleCategory.production){{
            tier = t;
            yieldBonus = yield;
            speedPenalty = slowdown;
            flatPowerCost = flatCost;
            exclusiveGroup = "efficiency";
            fit = itemProducers;
            craftTime = time;
            recipe = inputs;
            cost = 1f + t;
        }};
    }
}
