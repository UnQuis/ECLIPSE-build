package eclipse.content.logistics.liquidoverflowvalve;

import eclipse.content.logistics.*;
import eclipse.content.transport.polymerliquidblocks.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;

import static eclipse.content.materials.copper.Copper.*;
import static mindustry.type.ItemStack.*;

public class LiquidOverflowValve extends BlockDefinition{
    public static Block liquidOverflowValve;

    public LiquidOverflowValve(){
        name = "Liquid Overflow Valve";
        description = "Sends liquid from the back straight on; only what the front can't take goes left, then right.";
        wiki = """
            Liquid from the back goes straight on; only what the front cannot take goes left, then right. Use it to feed a main consumer first and send the surplus elsewhere.
            """;
    }

    @Override
    public Block create(){
        return liquidOverflowValve = new LiquidValve("liquid-overflow-valve"){{
            requirements(Category.liquid, with(Items.metaglass, 8, Items.lead, 6, Items.graphite, 4, copperGear, 2));
            health = 80;
            mode = Mode.overflow;
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.liquidRouter;
    }

    @Override
    public Content menuAfter(){
        return PolymerLiquidBlocks.polymerLiquidRouter;
    }
}
