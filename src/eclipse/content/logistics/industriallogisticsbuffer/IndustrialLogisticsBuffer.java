package eclipse.content.logistics.industriallogisticsbuffer;

import eclipse.content.logistics.*;
import eclipse.content.logistics.smalllogisticsbuffer.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;

import static eclipse.content.materials.aluminium.Aluminium.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static mindustry.type.ItemStack.*;

public class IndustrialLogisticsBuffer extends BlockDefinition{
    public static Block industrialBuffer;

    public IndustrialLogisticsBuffer(){
        name = "Industrial Logistics Buffer";
        description = "Stores up to 200 items and exports them through the front at up to 60 items/s. Can keep a reserve of one item and only export a chosen item. Needs power.";
        wiki = """
            Stores up to 200 items, can keep a reserve and can export only one chosen item. Needs power.
            """;
    }

    @Override
    public Block create(){
        return industrialBuffer = new LogisticsBuffer("industrial-logistics-buffer"){{
            requirements(Category.distribution, with(Items.titanium, 40, Items.silicon, 30, aluminium, 20, microchip, 4, industrialBearing, 4, precisionComponent, 2));
            size = 2;
            health = 500;
            capacity = 200;
            itemsPerSecond = 60f;
            outputFilter = true;
            consumePower(0.2f);
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return SmallLogisticsBuffer.smallBuffer;
    }

    @Override
    public Content menuAfter(){
        return SmallLogisticsBuffer.smallBuffer;
    }
}
