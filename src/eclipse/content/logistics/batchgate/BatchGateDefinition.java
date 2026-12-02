package eclipse.content.logistics.batchgate;

import eclipse.content.logistics.advanceditemfilter.*;
import eclipse.content.logistics.threewaysorter.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;

import static eclipse.content.materials.titanium.Titanium.*;
import static mindustry.type.ItemStack.*;

public class BatchGateDefinition extends BlockDefinition{
    public static Block batchGate;

    public BatchGateDefinition(){
        name = "Batch Gate";
        description = "Collects a set number of items (2, 5, 10 or 20) from the back, then releases the whole batch through the front.";
        wiki = """
            Collects a set number of items (2, 5, 10 or 20) from the back, then releases the whole batch through the front. Useful for machines that should get full loads.
            """;
    }

    @Override
    public Block create(){
        return batchGate = new BatchGate("batch-gate"){{
            requirements(Category.distribution, with(Items.titanium, 6, Items.lead, 6, Items.silicon, 4, titaniumSpring, 2));
            health = 80;
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return ThreeWaySorter.threeWaySorter;
    }

    @Override
    public Content menuAfter(){
        return AdvancedItemFilterDefinition.advancedItemFilter;
    }
}
