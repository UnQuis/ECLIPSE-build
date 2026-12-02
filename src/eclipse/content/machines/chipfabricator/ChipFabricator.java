package eclipse.content.machines.chipfabricator;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.siliconrefinery.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.production.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.polymers.Polymers.*;
import static mindustry.type.ItemStack.*;

public class ChipFabricator extends Machine{
    public static Block chipFabricator;

    public ChipFabricator(){
        name = "Chip Fabricator";
        description = "Etches high-purity silicon and builds transistors into it, packaged in polyethylene: one microchip per cycle.";
        kind = Kind.electronics;
        wiki = """
            Etches microchips from high-purity silicon, copper wire and polyethylene.
            """;
    }

    @Override
    public Block create(){
        return chipFabricator = new GenericCrafter("chip-fabricator"){{
            requirements(Category.crafting, with(Items.copper, 80, Items.lead, 60, Items.silicon, 60, Items.titanium, 40, precisionComponent, 10, industrialBearing, 5));
            size = 2;
            health = 320;
            itemCapacity = 10;
            craftTime = 90f;
            consumeItems(with(highPuritySilicon, 1, transistor, 2, polyethylene, 1)); //a chip is many transistors: it costs more than its parts
            consumePower(8f); //480/s, the transistor's tier
            outputItem = new ItemStack(microchip, 1);
            craftEffect = Fx.pulverizeSmall;
            drawer = new DrawMulti(new DrawDefault(), new DrawGlowRegion(){{ color = Color.valueOf("6dff9a"); }},
                new Animations.DrawMove("-head"){{ slideX = 3f; period = 90f; }});
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return SiliconRefinery.siliconRefinery;
    }

    @Override
    public Content menuAfter(){
        return SiliconRefinery.siliconRefinery;
    }
}
