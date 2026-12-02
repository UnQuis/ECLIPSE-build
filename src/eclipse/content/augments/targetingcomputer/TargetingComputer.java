package eclipse.content.augments.targetingcomputer;

import eclipse.content.augments.*;
import eclipse.content.augments.AugmentModule.*;
import eclipse.content.machines.advancedmoduleassembler.*;
import eclipse.content.machines.basicmoduleassembler.*;
import eclipse.defs.*;
import java.util.*;
import mindustry.content.*;

import static eclipse.content.augments.AugmentContent.*;
import static eclipse.content.materials.aluminium.Aluminium.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static mindustry.type.ItemStack.*;

public class TargetingComputer extends ModuleFamily{
    public static AugmentModule targetingComputer1, targetingComputer2;

    public TargetingComputer(){
        text("targeting-computer-1", "Targeting Computer I",
            "Removes half of the turret's spread.");
        text("targeting-computer-2", "Targeting Computer II",
            "Removes all of the turret's spread.");
        wiki = """
            Removes part (or all) of the turret's random spread. Fragments, mines and other bullets its shots release keep their own spread.
            """;
    }

    @Override
    public void create(){
        targetingComputer1 = module("targeting-computer-1", ModuleCategory.military, 1, 0.2f, 360f, with(Items.silicon, 25, Items.copper, 20, Items.metaglass, 10),
            m -> { m.accuracy = 0.5f; m.fit = turrets; });
        targetingComputer2 = module("targeting-computer-2", ModuleCategory.military, 2, 0.4f, 600f, with(microchip, 8, highPuritySilicon, 5, aluminium, 10),
            m -> { m.accuracy = 1f; m.fit = turrets; });
    }

    @Override
    public void research(Research r){
        r.after(BasicModuleAssembler.basicModuleAssembler, targetingComputer1);
        r.after(AdvancedModuleAssembler.advancedModuleAssembler, targetingComputer2);
    }
}
