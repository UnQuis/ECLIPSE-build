package eclipse.content.augments.thermalrecovery;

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
import static eclipse.content.materials.superalloy.Superalloy.*;
import static eclipse.content.materials.vanadium.Vanadium.*;
import static mindustry.type.ItemStack.*;

public class ThermalRecovery extends ModuleFamily{
    public static AugmentModule thermalRecovery1, thermalRecovery2, thermalRecovery3;

    public ThermalRecovery(){
        text("thermal-recovery-1", "Thermal Recovery I",
            "Turns 10% of a hot machine's waste heat into power for the grid. Works best on heat producers such as the fission reactor.");
        text("thermal-recovery-2", "Thermal Recovery II",
            "Turns 20% of a hot machine's waste heat into power for the grid.");
        text("thermal-recovery-3", "Thermal Recovery III",
            "Turns 30% of a hot machine's waste heat into power for the grid.");
        wiki = """
            Turns a hot machine's waste heat into power for the grid. Strongest on heat producers such as the Fission Reactor.
            """;
    }

    @Override
    public void create(){
        thermalRecovery1 = module("thermal-recovery-1", ModuleCategory.energy, 1, 0f, 360f, with(Items.copper, 20, Items.graphite, 15, Items.metaglass, 10),
            m -> { m.thermalRecovery = 0.10f; m.fit = hotMachines; });
        thermalRecovery2 = module("thermal-recovery-2", ModuleCategory.energy, 2, 0f, 600f, with(microchip, 5, aluminium, 10, Items.copper, 20),
            m -> { m.thermalRecovery = 0.20f; m.fit = hotMachines; });
        thermalRecovery3 = module("thermal-recovery-3", ModuleCategory.energy, 3, 0f, 900f, with(microchip, 10, vanadium, 8, superalloy, 8),
            m -> { m.thermalRecovery = 0.30f; m.fit = hotMachines; });
    }

    @Override
    public void research(Research r){
        r.after(BasicModuleAssembler.basicModuleAssembler, thermalRecovery1);
        r.after(AdvancedModuleAssembler.advancedModuleAssembler, thermalRecovery2);
        r.after(thermalRecovery2, thermalRecovery3);
    }
}
