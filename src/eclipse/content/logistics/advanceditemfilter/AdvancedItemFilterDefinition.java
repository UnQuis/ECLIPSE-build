package eclipse.content.logistics.advanceditemfilter;

import eclipse.content.logistics.threewaysorter.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;

import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static mindustry.type.ItemStack.*;

public class AdvancedItemFilterDefinition extends BlockDefinition{
    public static Block advancedItemFilter;

    public AdvancedItemFilterDefinition(){
        name = "Advanced Item Filter";
        description = "Filters a whole list of items: passing items go straight on, the rest alternate left and right. Allow-list or deny-list mode.\nHandles 30 items/s.";
        wiki = """
            Filters a whole list of items. Allow mode: listed items go straight, others to the sides. Deny mode: the reverse.
            """;
    }

    @Override
    public Block create(){
        return advancedItemFilter = new AdvancedItemFilter("advanced-item-filter"){{
            requirements(Category.distribution, with(Items.titanium, 6, Items.silicon, 6, microchip, 1, precisionComponent, 1, circuitBoard, 1));
            health = 80;
            itemsPerSecond = 30f;
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return ThreeWaySorter.threeWaySorter;
    }

    @Override
    public Content menuAfter(){
        return ThreeWaySorter.threeWaySorter;
    }
}
