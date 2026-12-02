package eclipse.content.augments.pressurestabilizer;

import eclipse.content.augments.*;
import eclipse.content.machines.advancedmoduleassembler.*;
import eclipse.content.machines.basicmoduleassembler.*;
import eclipse.defs.*;
import java.util.*;
import mindustry.content.*;

import static eclipse.content.augments.AugmentContent.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.glass.Glass.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static mindustry.type.ItemStack.*;

public class PressureStabilizer extends ModuleFamily{
    public static AugmentModule pressureStabilizer1, pressureStabilizer2;

    public PressureStabilizer(){
        text("pressure-stabilizer-1", "Pressure Stabilizer I",
            "A pressurized reactor reaches operating pressure 50% faster and loses it more slowly.");
        text("pressure-stabilizer-2", "Pressure Stabilizer II",
            "A pressurized reactor reaches operating pressure twice as fast and loses it more slowly.");
        wiki = """
            Pressurized reactors reach operating pressure faster and lose it more slowly while idle.
            """;
    }

    @Override
    public void create(){
        pressureStabilizer1 = chemical("pressure-stabilizer", 1, 0.2f, 360f, with(Items.titanium, 15, reinforcedGlass, 10, Items.silicon, 10), m -> {
            m.pressureBoost = 0.5f;
            m.fit = pressurized;
        });
        pressureStabilizer2 = chemical("pressure-stabilizer", 2, 0.4f, 600f, with(microchip, 6, superalloy, 8, reinforcedGlass, 10), m -> {
            m.pressureBoost = 1f;
            m.fit = pressurized;
        });
    }

    @Override
    public void research(Research r){
        r.after(BasicModuleAssembler.basicModuleAssembler, pressureStabilizer1);
        r.after(AdvancedModuleAssembler.advancedModuleAssembler, pressureStabilizer2);
    }
}
