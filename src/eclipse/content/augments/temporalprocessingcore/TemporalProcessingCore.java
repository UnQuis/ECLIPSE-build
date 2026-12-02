package eclipse.content.augments.temporalprocessingcore;

import eclipse.content.augments.*;
import eclipse.content.augments.AugmentModule.*;
import eclipse.content.machines.experimentalaugmentationfacility.*;
import eclipse.defs.*;
import java.util.*;
import mindustry.content.*;

import static eclipse.content.augments.AugmentContent.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.lithium.Lithium.*;
import static eclipse.content.materials.surgesuperalloy.SurgeSuperalloy.*;
import static mindustry.type.ItemStack.*;

public class TemporalProcessingCore extends ModuleFamily{
    public static AugmentModule temporalProcessingCore;

    public TemporalProcessingCore(){
        text("temporal-processing-core", "Temporal Processing Core",
            "[purple]Legendary.[] After charging, bends time: the machine runs 4x as fast for 5 seconds. One per machine.");
        wiki = """
            Legendary: after charging, the machine runs 4 times as fast for 5 seconds. One per machine.
            """;
    }

    @Override
    public void create(){
        temporalProcessingCore = module("temporal-processing-core", ModuleCategory.legendary, 4, 5f, 3600f,
            with(Items.phaseFabric, 60, surgeSuperalloy, 40, lithium, 60, microchip, 50),
            m -> { m.overchargeBonus = 3f; m.legendary = true; m.fit = producers; });
    }

    @Override
    public void research(Research r){
        r.after(ExperimentalAugmentationFacility.experimentalFacility, temporalProcessingCore);
    }
}
