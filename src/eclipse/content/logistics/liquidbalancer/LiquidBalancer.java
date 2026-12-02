package eclipse.content.logistics.liquidbalancer;

import eclipse.content.logistics.*;
import eclipse.content.logistics.liquidoverflowvalve.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;

import static eclipse.content.materials.titanium.Titanium.*;
import static mindustry.type.ItemStack.*;

public class LiquidBalancer extends BlockDefinition{
    public static Block liquidBalancer;

    public LiquidBalancer(){
        name = "Liquid Balancer";
        description = "Divides liquid from the back evenly between the left, front and right.";
        wiki = """
            Divides liquid from the back evenly between left, front and right.
            """;
    }

    @Override
    public Block create(){
        return liquidBalancer = new LiquidValve("liquid-balancer"){{
            requirements(Category.liquid, with(Items.metaglass, 10, Items.titanium, 6, Items.silicon, 4, titaniumGear, 2));
            health = 80;
            mode = Mode.balancer;
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return LiquidOverflowValve.liquidOverflowValve;
    }

    @Override
    public Content menuAfter(){
        return LiquidOverflowValve.liquidOverflowValve;
    }
}
