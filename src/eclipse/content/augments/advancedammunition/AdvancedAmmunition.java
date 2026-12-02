package eclipse.content.augments.advancedammunition;

import eclipse.content.augments.*;
import eclipse.content.augments.AugmentModule.*;
import eclipse.content.machines.advancedmoduleassembler.*;
import eclipse.content.machines.basicmoduleassembler.*;
import eclipse.defs.*;
import mindustry.content.*;

import static eclipse.content.augments.AugmentContent.*;
import static eclipse.content.materials.EclipseItems.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static mindustry.type.ItemStack.*;

public class AdvancedAmmunition extends ModuleFamily{
    public static AugmentModule advancedAmmunition1, advancedAmmunition2, advancedAmmunition3;

    public AdvancedAmmunition(){
        text("advanced-ammunition-1", "Advanced Ammunition I",
            "The turret's shots deal 10% more damage.");
        text("advanced-ammunition-2", "Advanced Ammunition II",
            "The turret's shots deal 20% more damage.");
        text("advanced-ammunition-3", "Advanced Ammunition III",
            "The turret's shots deal 30% more damage.");
        wiki = """
            The turret's shots deal more damage. Works on lasers and beams too.
            """;
    }

    @Override
    public void create(){
        advancedAmmunition1 = module("advanced-ammunition-1", ModuleCategory.military, 1, 0.3f, 360f, with(Items.graphite, 20, Items.silicon, 15, Items.titanium, 10),
            m -> { m.damageBonus = 0.1f; m.fit = turrets; });
        advancedAmmunition2 = module("advanced-ammunition-2", ModuleCategory.military, 2, 0.6f, 600f, with(tungstenCarbide, 6, microchip, 5, Items.thorium, 10),
            m -> { m.damageBonus = 0.2f; m.fit = turrets; });
        advancedAmmunition3 = module("advanced-ammunition-3", ModuleCategory.military, 3, 1f, 900f, with(tungstenCarbide, 10, microchip, 10, Items.surgeAlloy, 5),
            m -> { m.damageBonus = 0.3f; m.fit = turrets; });
    }

    @Override
    public void research(Research r){
        r.after(BasicModuleAssembler.basicModuleAssembler, advancedAmmunition1);
        r.after(AdvancedModuleAssembler.advancedModuleAssembler, advancedAmmunition2);
        r.after(advancedAmmunition2, advancedAmmunition3);
    }
}
