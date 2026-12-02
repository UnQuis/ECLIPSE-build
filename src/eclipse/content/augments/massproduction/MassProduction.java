package eclipse.content.augments.massproduction;

import eclipse.content.augments.*;
import eclipse.content.augments.AugmentModule.*;
import eclipse.content.machines.advancedmoduleassembler.*;
import eclipse.defs.*;
import java.util.*;
import mindustry.content.*;

import static eclipse.content.augments.AugmentContent.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static mindustry.type.ItemStack.*;

public class MassProduction extends ModuleFamily{
    public static AugmentModule massProduction;

    public MassProduction(){
        text("mass-production", "Mass Production",
            "A machine configuration: 40% faster and 20% more output per cycle, but it consumes enormous amounts of power. One per machine.");
        wiki = """
            A machine configuration: faster and more output per cycle, at an enormous power cost. One per machine.
            """;
    }

    @Override
    public void create(){
        massProduction = module("mass-production", ModuleCategory.industrial, 3, 1f, 900f, with(microchip, 12, superalloy, 10, Items.plastanium, 10),
            m -> { m.speedBonus = 0.4f; m.yieldBonus = 0.2f; m.recycleFraction = 0f; m.relativePowerCost = 1.5f; m.exclusiveGroup = "efficiency";
                m.unique = true; m.fit = itemProducers; });
    }

    @Override
    public void research(Research r){
        r.after(AdvancedModuleAssembler.advancedModuleAssembler, massProduction);
    }
}
