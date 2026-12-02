package eclipse.content.logistics.reservevalve;

import eclipse.content.logistics.*;
import eclipse.content.logistics.liquidbalancer.*;
import eclipse.content.logistics.liquidoverflowvalve.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;

import static eclipse.content.materials.titanium.Titanium.*;
import static mindustry.type.ItemStack.*;

public class ReserveValve extends BlockDefinition{
    public static Block reserveValve;

    public ReserveValve(){
        name = "Reserve Valve";
        description = "Place it after a tank: it only lets liquid out while the tank is above the chosen level, keeping a reserve.";
        wiki = """
            Place it after a tank and pick a level: it only lets liquid out while the tank is above that level. Keep coolant or fuel in reserve for important machines.
            """;
    }

    @Override
    public Block create(){
        return reserveValve = new LiquidValve("reserve-valve"){{
            requirements(Category.liquid, with(Items.metaglass, 10, Items.titanium, 6, Items.silicon, 6, titaniumGear, 2));
            health = 80;
            mode = Mode.reserve;
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return LiquidOverflowValve.liquidOverflowValve;
    }

    @Override
    public Content menuAfter(){
        return LiquidBalancer.liquidBalancer;
    }
}
