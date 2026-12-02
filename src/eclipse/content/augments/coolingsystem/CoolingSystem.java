package eclipse.content.augments.coolingsystem;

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
import static eclipse.content.materials.glass.Glass.*;
import static mindustry.type.ItemStack.*;

public class CoolingSystem extends ModuleFamily{
    public static AugmentModule coolingSystem1, coolingSystem2;

    public CoolingSystem(){
        text("cooling-system-1", "Cooling System I",
            "The turret sheds heat 50% faster, preventing rapid-fire overheating.");
        text("cooling-system-2", "Cooling System II",
            "The turret sheds heat twice as fast, preventing rapid-fire overheating.");
        wiki = """
            The turret sheds Rapid Fire heat faster, so it overheats less or never.
            """;
    }

    @Override
    public void create(){
        coolingSystem1 = module("cooling-system-1", ModuleCategory.military, 1, 0.2f, 360f, with(Items.metaglass, 15, Items.titanium, 10, Items.silicon, 10),
            m -> { m.coolingBonus = 0.5f; m.fit = turrets; });
        coolingSystem2 = module("cooling-system-2", ModuleCategory.military, 2, 0.4f, 600f, with(reinforcedGlass, 10, aluminium, 10, microchip, 4),
            m -> { m.coolingBonus = 1f; m.fit = turrets; });
    }

    @Override
    public void research(Research r){
        r.after(BasicModuleAssembler.basicModuleAssembler, coolingSystem1);
        r.after(AdvancedModuleAssembler.advancedModuleAssembler, coolingSystem2);
    }
}
