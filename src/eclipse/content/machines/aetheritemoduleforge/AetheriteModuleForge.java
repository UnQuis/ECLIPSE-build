package eclipse.content.machines.aetheritemoduleforge;

import arc.graphics.*;
import eclipse.content.augments.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.experimentalaugmentationfacility.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.aetherite.Aetherite.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.surgesuperalloy.SurgeSuperalloy.*;
import static mindustry.type.ItemStack.*;

public class AetheriteModuleForge extends Machine{
    public static Block aetheriteForge;

    public AetheriteModuleForge(){
        name = "Aetherite Module Forge";
        description = "Builds Tier V modules around aetherite crystals.";
        kind = Kind.assembler;
        wiki = """
            Builds Tier V modules around aetherite crystals.
            """;
    }

    @Override
    public Block create(){
        return aetheriteForge = new ModuleAssembler("aetherite-module-forge"){{
            requirements(Category.crafting, with(aetherite, 60, Items.phaseFabric, 40, experimentalCore, 10, controlUnit, 10, surgeSuperalloy, 30));
            size = 3;
            health = 1100;
            minTier = maxTier = 5;
            itemCapacity = 80;
            consumePower(6f);
            drawer = new DrawMulti(new DrawDefault(), new DrawGlowRegion("-crystal"){{ color = Color.valueOf("7fe0ff"); alpha = 0.85f; glowScale = 5f; }},
                Animations.spin("-ring", 2f, 0f, 7.5f));
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return ExperimentalAugmentationFacility.experimentalFacility;
    }

    @Override
    public Content menuAfter(){
        return ExperimentalAugmentationFacility.experimentalFacility;
    }
}
