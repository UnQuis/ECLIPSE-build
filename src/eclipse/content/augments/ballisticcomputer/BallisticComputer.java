package eclipse.content.augments.ballisticcomputer;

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

public class BallisticComputer extends ModuleFamily{
    public static AugmentModule ballisticComputer;

    public BallisticComputer(){
        text("ballistic-computer", "Ballistic Computer",
            "Shots fly 50% faster over the same range, making fast targets easier to hit.");
        wiki = """
            Shots fly 50% faster over the same range, so fast targets are easier to hit. Beams and lasers are not affected.
            """;
    }

    @Override
    public void create(){
        ballisticComputer = module("ballistic-computer", ModuleCategory.military, 2, 0.4f, 600f, with(microchip, 8, superalloy, 6, Items.titanium, 15),
            m -> { m.projectileSpeed = 0.5f; m.fit = turrets; });
    }

    @Override
    public void research(Research r){
        r.after(AdvancedModuleAssembler.advancedModuleAssembler, ballisticComputer);
    }
}
