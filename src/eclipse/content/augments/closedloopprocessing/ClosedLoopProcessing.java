package eclipse.content.augments.closedloopprocessing;

import eclipse.content.augments.*;
import eclipse.content.augments.AugmentModule.*;
import eclipse.content.machines.advancedmoduleassembler.*;
import eclipse.defs.*;
import java.util.*;

import static eclipse.content.augments.AugmentContent.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.platinum.Platinum.*;
import static eclipse.content.materials.polymers.Polymers.*;
import static mindustry.type.ItemStack.*;

public class ClosedLoopProcessing extends ModuleFamily{
    public static AugmentModule closedLoopProcessing;

    public ClosedLoopProcessing(){
        text("closed-loop-processing", "Closed-Loop Processing",
            "A machine configuration: returns 15% of inputs, recycles 10% as scrap and recovers half of any acidic waste. One per machine.");
        wiki = """
            A machine configuration: returns part of the inputs, recycles some as scrap and recovers half of any acidic waste. One per machine.
            """;
    }

    @Override
    public void create(){
        closedLoopProcessing = module("closed-loop-processing", ModuleCategory.industrial, 3, 0.8f, 900f, with(microchip, 12, polyethylene, 20, platinum, 4),
            m -> { m.inputSaving = 0.15f; m.recycleFraction = 0.1f; m.wasteRecovery = 0.5f; m.unique = true;
                m.fit = itemConsumers; });
    }

    @Override
    public void research(Research r){
        r.after(AdvancedModuleAssembler.advancedModuleAssembler, closedLoopProcessing);
    }
}
