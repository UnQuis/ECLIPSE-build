package eclipse.content.augments.quantumaccelerator;

import eclipse.content.augments.*;
import eclipse.content.augments.AugmentModule.*;
import eclipse.content.machines.experimentalaugmentationfacility.*;
import eclipse.defs.*;
import java.util.*;
import mindustry.content.*;

import static eclipse.content.augments.AugmentContent.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.platinum.Platinum.*;
import static eclipse.content.materials.surgesuperalloy.SurgeSuperalloy.*;
import static mindustry.type.ItemStack.*;

public class QuantumAccelerator extends ModuleFamily{
    public static AugmentModule quantumAccelerator;

    public QuantumAccelerator(){
        text("quantum-accelerator", "Quantum Accelerator",
            "[purple]Legendary.[] Makes the machine work 2.5 times as fast, using exotic energy. One per machine.");
        wiki = """
            Legendary: the machine works 2.5 times as fast, at a high power cost. One per machine.
            """;
    }

    @Override
    public void create(){
        quantumAccelerator = module("quantum-accelerator", ModuleCategory.legendary, 4, 6f, 3600f,
            with(Items.phaseFabric, 60, surgeSuperalloy, 40, microchip, 60, platinum, 30),
            m -> { m.speedBonus = 1.5f; m.relativePowerCost = 2f; m.legendary = true; m.fit = producers; });
    }

    @Override
    public void research(Research r){
        r.after(ExperimentalAugmentationFacility.experimentalFacility, quantumAccelerator);
    }
}
