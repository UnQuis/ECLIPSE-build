package eclipse.content.augments.advanceddrillhead;

import eclipse.content.augments.*;
import eclipse.content.augments.AugmentModule.*;
import eclipse.content.machines.advancedmoduleassembler.*;
import eclipse.content.machines.basicmoduleassembler.*;
import eclipse.defs.*;
import mindustry.content.*;

import static eclipse.content.augments.AugmentContent.*;
import static eclipse.content.materials.EclipseItems.*;
import static eclipse.content.materials.chromium.Chromium.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static mindustry.type.ItemStack.*;

public class AdvancedDrillHead extends ModuleFamily{
    public static AugmentModule advancedDrillHead1, advancedDrillHead2;

    public AdvancedDrillHead(){
        text("advanced-drill-head-1", "Advanced Drill Head I",
            "Drills extract 15% more ore per cycle, without slowing down.\nCannot be combined with other efficiency modules.");
        text("advanced-drill-head-2", "Advanced Drill Head II",
            "Drills extract 30% more ore per cycle, without slowing down.\nCannot be combined with other efficiency modules.");
        wiki = """
            Drills extract more ore per cycle without slowing down. It cannot share a drill with other efficiency modules.
            """;
    }

    @Override
    public void create(){
        advancedDrillHead1 = module("advanced-drill-head-1", ModuleCategory.mining, 1, 0.5f, 360f, with(tungstenCarbide, 5, Items.silicon, 15, Items.graphite, 10),
            m -> { m.yieldBonus = 0.15f; m.exclusiveGroup = "efficiency"; m.fit = drills; });
        advancedDrillHead2 = module("advanced-drill-head-2", ModuleCategory.mining, 2, 1f, 600f, with(tungstenCarbide, 12, microchip, 6, chromium, 10),
            m -> { m.yieldBonus = 0.3f; m.exclusiveGroup = "efficiency"; m.fit = drills; });
    }

    @Override
    public void research(Research r){
        r.after(BasicModuleAssembler.basicModuleAssembler, advancedDrillHead1);
        r.after(AdvancedModuleAssembler.advancedModuleAssembler, advancedDrillHead2);
    }
}
