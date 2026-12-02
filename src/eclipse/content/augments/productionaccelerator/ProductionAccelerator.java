package eclipse.content.augments.productionaccelerator;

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
import static eclipse.content.materials.superalloy.Superalloy.*;
import static eclipse.content.materials.surgesuperalloy.SurgeSuperalloy.*;
import static mindustry.type.ItemStack.*;

public class ProductionAccelerator extends ModuleFamily{
    public static AugmentModule productionAccelerator1, productionAccelerator2, productionAccelerator3, productionAccelerator5, productionAccelerator4;

    public ProductionAccelerator(){
        text("production-accelerator-1", "Production Accelerator I",
            "Makes the attached machine work 10% faster. The coupler draws extra power to drive it.");
        text("production-accelerator-2", "Production Accelerator II",
            "Makes the attached machine work 20% faster. The coupler draws extra power to drive it.");
        text("production-accelerator-3", "Production Accelerator III",
            "Makes the attached machine work 35% faster. The coupler draws a lot of extra power to drive it.");
        text("production-accelerator-5", "Production Accelerator V",
            "Aetherite-powered. The machine works 70% faster, at a lower power cost than tier IV.");
        text("production-accelerator-4", "Production Accelerator IV",
            "Experimental. The machine works 50% faster at a very high power cost.");
        wiki = """
            Makes the machine work faster. The coupler draws extra power for it, partly a flat amount and partly in proportion to the machine's own power use, so it costs most on power-hungry machines.
            The stronger the tier, the bigger the boost and the power cost. A second accelerator on the same machine counts half.
            """;
    }

    @Override
    public void create(){
        productionAccelerator1 = accelerator(1, 0.10f, 0.25f, 0.3f, 360f, with(Items.silicon, 20, Items.lead, 20, Items.graphite, 10));
        productionAccelerator2 = accelerator(2, 0.20f, 0.5f, 0.5f, 600f, with(microchip, 5, aluminium, 10, Items.silicon, 20));
        productionAccelerator3 = accelerator(3, 0.35f, 1f, 0.8f, 900f, with(microchip, 10, superalloy, 10, Items.surgeAlloy, 5));
        productionAccelerator5 = module("production-accelerator-5", ModuleCategory.production, 5, 2f, 1200f, with(aetherite, 15, Items.phaseFabric, 10, microchip, 20),
            m -> { m.speedBonus = 0.7f; m.relativePowerCost = 0.8f; m.fit = producers; });
        productionAccelerator4 = module("production-accelerator-4", ModuleCategory.production, 4, 2f, 1200f, with(microchip, 20, Items.phaseFabric, 10, surgeSuperalloy, 6),
            m -> { m.speedBonus = 0.5f; m.relativePowerCost = 1.2f; m.fit = producers; });
    }

    @Override
    public void research(Research r){
        r.after(BasicModuleAssembler.basicModuleAssembler, productionAccelerator1);
        r.after(AdvancedModuleAssembler.advancedModuleAssembler, productionAccelerator2);
        r.after(productionAccelerator2, productionAccelerator3);
        r.after(AetheriteModuleForge.aetheriteForge, productionAccelerator5);
        r.after(ExperimentalAugmentationFacility.experimentalFacility, productionAccelerator4);
    }

    static AugmentModule accelerator(int t, float bonus, float flatCost, float relativeCost, float time, ItemStack[] inputs){
        return new AugmentModule("production-accelerator-" + t, ModuleCategory.production){{
            tier = t;
            speedBonus = bonus;
            flatPowerCost = flatCost; //per tick, like consumePower()
            relativePowerCost = relativeCost;
            fit = producers;
            craftTime = time;
            recipe = inputs;
            cost = 1f + t;
        }};
    }
}
