package eclipse.content.turrets.casingfabricator;

import eclipse.content.turrets.bombard.*;
import eclipse.content.turrets.payloadcatapult.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.payloads.*;

import static eclipse.content.materials.machineparts.MachineParts.*;
import static mindustry.type.ItemStack.*;

public class CasingFabricator extends BlockDefinition{
    public static Block casingFabricator;

    public CasingFabricator(){
        name = "Casing Fabricator";
        description = "Builds empty containers, vaults, liquid containers, liquid tanks, batteries and large batteries from their usual building materials, and pushes them out onto a payload conveyor. Made to supply the Payload Catapult. Needs power.";
        wiki = """
            Serpulo has no Constructor, so this is how the Payload Catapult gets its shells. Choose which block to build, feed it that block's building materials, and point its output at a payload conveyor that leads into the catapult. Small shells (a container, a battery) are quick and cheap; vaults and large tanks hold far more, for far bigger shots.
            """;
    }

    @Override
    public Block create(){
        return casingFabricator = new Constructor("casing-fabricator"){{
            requirements(Category.units, with(Items.titanium, 120, Items.silicon, 80, Items.graphite, 80, industrialBearing, 6, precisionComponent, 4));
            size = 3;
            filter = CatapultTurret.shells();
            minBlockSize = 1;
            maxBlockSize = 3;
            consumePower(2f);
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return BombardDefinition.bombard;
    }

    @Override
    public Content menuAfter(){
        return Blocks.payloadRouter;
    }
}
