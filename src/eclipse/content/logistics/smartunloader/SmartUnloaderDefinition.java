package eclipse.content.logistics.smartunloader;

import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;

import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static mindustry.type.ItemStack.*;

public class SmartUnloaderDefinition extends BlockDefinition{
    public static Block smartUnloader;

    public SmartUnloaderDefinition(){
        name = "Smart Unloader";
        description = "Unloads up to three chosen items from adjacent containers, taking turns. As fast as a vanilla unloader; never loads into storage.";
        wiki = """
            Unloads up to three chosen item types from adjacent containers, taking turns. Like the vanilla unloader, it never loads into storage.
            """;
    }

    @Override
    public Block create(){
        return smartUnloader = new SmartUnloader("smart-unloader"){{
            requirements(Category.distribution, with(Items.titanium, 30, Items.silicon, 30, microchip, 3, precisionComponent, 2, titaniumSpring, 4, circuitBoard, 2));
            health = 120;
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.unloader;
    }

    @Override
    public Content menuAfter(){
        return Blocks.unloader;
    }
}
