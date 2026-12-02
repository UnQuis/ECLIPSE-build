package eclipse.content.logistics.threewaysorter;

import eclipse.content.logistics.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;

import static eclipse.content.materials.copper.Copper.*;
import static mindustry.type.ItemStack.*;

public class ThreeWaySorter extends BlockDefinition{
    public static Block threeWaySorter;

    public ThreeWaySorter(){
        name = "Three-Way Item Sorter";
        description = "Routes up to three chosen items to the left, front or right. Input from the back. Other items go to a fallback side or wait on the belt; a blocked route holds its item instead of losing it.\nHandles 30 items/s. Like vanilla sorters, it needs a belt between it and other instant routers.";
        wiki = """
            Sends up to three chosen items to the left, front or right; input from the back. Other items go to a fallback side, or wait on the belt if you set none. A blocked route holds its item instead of losing it. Tap it to set the rules.
            """;
    }

    @Override
    public Block create(){
        return threeWaySorter = new FilterRouter("three-way-sorter"){{
            requirements(Category.distribution, with(Items.lead, 4, Items.copper, 4, Items.graphite, 2, Items.silicon, 2, copperGear, 2));
            health = 80;
            slots = 3;
            itemsPerSecond = 30f;
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.sorter;
    }

    @Override
    public Content menuAfter(){
        return Blocks.invertedSorter;
    }
}
