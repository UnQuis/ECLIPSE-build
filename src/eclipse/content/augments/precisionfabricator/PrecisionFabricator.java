package eclipse.content.augments.precisionfabricator;

import eclipse.content.augments.*;
import eclipse.content.augments.AugmentModule.*;
import eclipse.content.machines.advancedmoduleassembler.*;
import eclipse.content.machines.basicmoduleassembler.*;
import eclipse.content.machines.experimentalaugmentationfacility.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;

import static eclipse.content.augments.AugmentContent.*;
import static eclipse.content.materials.EclipseItems.*;
import static eclipse.content.materials.chromium.Chromium.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static mindustry.type.ItemStack.*;

public class PrecisionFabricator extends ModuleFamily{
    public static AugmentModule precisionFabricator1, precisionFabricator2, precisionFabricator3, precisionFabricator4;

    public PrecisionFabricator(){
        text("precision-fabricator-1", "Precision Fabricator I",
            "Returns 10% of the items the machine consumes each cycle.\nCannot be combined with an Output Amplifier on the same machine.");
        text("precision-fabricator-2", "Precision Fabricator II",
            "Returns 20% of the items the machine consumes each cycle.\nCannot be combined with an Output Amplifier on the same machine.");
        text("precision-fabricator-3", "Precision Fabricator III",
            "Returns 30% of the items the machine consumes each cycle.\nCannot be combined with an Output Amplifier on the same machine.");
        text("precision-fabricator-4", "Precision Fabricator IV",
            "Experimental. Returns 40% of consumed items.\nCannot be combined with other efficiency modules.");
        wiki = """
            Returns part of the items the machine consumes each cycle, so the same inputs go further.
            It cannot share a machine with an Output Amplifier.
            """;
    }

    @Override
    public void create(){
        precisionFabricator1 = fabricator(1, 0.10f, 0.3f, 360f, with(Items.silicon, 20, Items.copper, 20, Items.metaglass, 10));
        precisionFabricator2 = fabricator(2, 0.20f, 0.6f, 600f, with(microchip, 8, tungstenCarbide, 5, chromium, 10));
        precisionFabricator3 = fabricator(3, 0.30f, 1f, 900f, with(microchip, 12, tungstenCarbide, 10, highPuritySilicon, 10));
        precisionFabricator4 = module("precision-fabricator-4", ModuleCategory.production, 4, 1.5f, 1200f, with(microchip, 20, Items.phaseFabric, 10, tungstenCarbide, 15),
            m -> { m.inputSaving = 0.4f; m.exclusiveGroup = "efficiency"; m.fit = itemConsumers; });
    }

    @Override
    public void research(Research r){
        r.after(BasicModuleAssembler.basicModuleAssembler, precisionFabricator1);
        r.after(AdvancedModuleAssembler.advancedModuleAssembler, precisionFabricator2);
        r.after(precisionFabricator2, precisionFabricator3);
        r.after(ExperimentalAugmentationFacility.experimentalFacility, precisionFabricator4);
    }

    static AugmentModule fabricator(int t, float saving, float flatCost, float time, ItemStack[] inputs){
        return new AugmentModule("precision-fabricator-" + t, ModuleCategory.production){{
            tier = t;
            inputSaving = saving;
            flatPowerCost = flatCost;
            exclusiveGroup = "efficiency";
            fit = itemConsumers;
            craftTime = time;
            recipe = inputs;
            cost = 1f + t;
        }};
    }
}
