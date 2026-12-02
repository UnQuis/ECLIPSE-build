package eclipse.content.augments.energyovercharger;

import eclipse.content.augments.*;
import eclipse.content.augments.AugmentModule.*;
import eclipse.content.machines.advancedmoduleassembler.*;
import eclipse.content.machines.basicmoduleassembler.*;
import eclipse.defs.*;
import java.util.*;
import mindustry.content.*;

import static eclipse.content.augments.AugmentContent.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.lithium.Lithium.*;
import static mindustry.type.ItemStack.*;

public class EnergyOvercharger extends ModuleFamily{
    public static AugmentModule energyOvercharger1, energyOvercharger2;

    public EnergyOvercharger(){
        text("energy-overcharger-1", "Energy Overcharger I",
            "Charges for 15 seconds, then pushes the machine 60% faster for 5 seconds.");
        text("energy-overcharger-2", "Energy Overcharger II",
            "Charges for 15 seconds, then pushes the machine twice as fast for 5 seconds.");
        wiki = """
            Charges for 15 seconds, then pushes the machine much faster for 5 seconds.
            """;
    }

    @Override
    public void create(){
        energyOvercharger1 = module("energy-overcharger-1", ModuleCategory.energy, 1, 0.8f, 360f, with(lithium, 10, Items.silicon, 20, Items.graphite, 10),
            m -> { m.overchargeBonus = 0.6f; m.fit = producers; });
        energyOvercharger2 = module("energy-overcharger-2", ModuleCategory.energy, 2, 1.5f, 600f, with(microchip, 8, lithium, 15, Items.surgeAlloy, 5),
            m -> { m.overchargeBonus = 1f; m.fit = producers; });
    }

    @Override
    public void research(Research r){
        r.after(BasicModuleAssembler.basicModuleAssembler, energyOvercharger1);
        r.after(AdvancedModuleAssembler.advancedModuleAssembler, energyOvercharger2);
    }
}
