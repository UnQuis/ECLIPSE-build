package eclipse.content.logistics.prioritymerger;

import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;

import static eclipse.content.materials.copper.Copper.*;
import static mindustry.type.ItemStack.*;

public class PriorityMergerDefinition extends BlockDefinition{
    public static Block priorityMerger;

    public PriorityMergerDefinition(){
        name = "Priority Merger";
        description = "Merges up to three lines (back, left, right) into the front.\nPriority mode: the top line always goes first, lower lines fill the gaps. Round-robin: lines take turns.\nHandles 30 items/s; items it can't take stay on their belts.";
        wiki = """
            Merges the back, left and right lines into the front. In priority mode the top line always goes first and the others fill the gaps; in round-robin they take turns.
            """;
    }

    @Override
    public Block create(){
        return priorityMerger = new PriorityMerger("priority-merger"){{
            requirements(Category.distribution, with(Items.lead, 4, Items.copper, 4, Items.graphite, 2, copperGear, 2));
            health = 80;
            itemsPerSecond = 30f;
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.overflowGate;
    }

    @Override
    public Content menuAfter(){
        return Blocks.underflowGate;
    }
}
