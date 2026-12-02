package eclipse.content.augments.capacitormodule;

import eclipse.content.augments.*;
import eclipse.content.augments.AugmentModule.*;
import eclipse.content.machines.advancedmoduleassembler.*;
import eclipse.content.machines.basicmoduleassembler.*;
import eclipse.defs.*;
import java.util.*;
import mindustry.content.*;

import static eclipse.content.augments.AugmentContent.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.lead.Lead.*;
import static eclipse.content.materials.lithium.Lithium.*;
import static eclipse.content.materials.vanadium.Vanadium.*;
import static mindustry.type.ItemStack.*;

public class CapacitorModule extends ModuleFamily{
    public static AugmentModule capacitorModule1, capacitorModule2;

    public CapacitorModule(){
        text("capacitor-module-1", "Capacitor Module I",
            "Stores 2000 power units from spare grid power and feeds them to the machine during power shortages.");
        text("capacitor-module-2", "Capacitor Module II",
            "Stores 6000 power units from spare grid power and feeds them to the machine during power shortages.");
        wiki = """
            Stores spare grid power and feeds it to the machine during shortages, keeping it running through dips.
            """;
    }

    @Override
    public void create(){
        capacitorModule1 = module("capacitor-module-1", ModuleCategory.energy, 1, 0f, 360f, with(leadAcidCell, 5, Items.silicon, 15, Items.copper, 20),
            m -> { m.capacitorCapacity = 2000f; m.fit = powered; });
        capacitorModule2 = module("capacitor-module-2", ModuleCategory.energy, 2, 0f, 600f, with(lithium, 15, microchip, 5, vanadium, 5),
            m -> { m.capacitorCapacity = 6000f; m.fit = powered; });
    }

    @Override
    public void research(Research r){
        r.after(BasicModuleAssembler.basicModuleAssembler, capacitorModule1);
        r.after(AdvancedModuleAssembler.advancedModuleAssembler, capacitorModule2);
    }
}
