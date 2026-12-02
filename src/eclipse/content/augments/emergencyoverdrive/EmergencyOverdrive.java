package eclipse.content.augments.emergencyoverdrive;

import eclipse.content.augments.*;
import eclipse.content.augments.AugmentModule.*;
import eclipse.content.machines.advancedmoduleassembler.*;
import eclipse.defs.*;
import java.util.*;
import mindustry.content.*;

import static eclipse.content.augments.AugmentContent.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.lithium.Lithium.*;
import static mindustry.type.ItemStack.*;

public class EmergencyOverdrive extends ModuleFamily{
    public static AugmentModule emergencyOverdrive;

    public EmergencyOverdrive(){
        text("emergency-overdrive", "Emergency Overdrive",
            "A machine configuration: after charging, bursts the machine to 2.5x speed for 5 seconds. Very power hungry. One per machine.");
        wiki = """
            A machine configuration: after charging, bursts the machine to 2.5x speed for 5 seconds. Very power hungry. One per machine.
            """;
    }

    @Override
    public void create(){
        emergencyOverdrive = module("emergency-overdrive", ModuleCategory.industrial, 3, 2.5f, 900f, with(microchip, 10, Items.surgeAlloy, 10, lithium, 15),
            m -> { m.overchargeBonus = 1.5f; m.unique = true; m.fit = producers; });
    }

    @Override
    public void research(Research r){
        r.after(AdvancedModuleAssembler.advancedModuleAssembler, emergencyOverdrive);
    }
}
