package eclipse.content.power.heatexchanger;

import eclipse.content.machines.geothermalheattap.*;
import eclipse.content.machines.sulfuricacidplant.*;
import eclipse.defs.*;
import eclipse.setup.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.heat.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.aluminium.Aluminium.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static mindustry.type.ItemStack.*;

public class HeatExchanger extends BlockDefinition{
    public static Block heatExchanger;

    public HeatExchanger(){
        name = "Heat Exchanger";
        description = "Collects heat from its back and sides and passes it out of the front. Use it to route waste heat from exothermic processes.";
        wiki = """
            Collects heat from its back and sides and sends it out of the front. Use it to route heat around corners or to collect waste heat from reactions.
            """;
    }

    @Override
    public Block create(){
        return heatExchanger = new HeatConductor("heat-exchanger"){{
            requirements(Category.crafting, with(aluminiumPlate, 15, Items.copper, 50, Items.graphite, 30, titaniumRod, 10));
            size = 3;
            health = 500;
            drawer = new DrawMulti(new DrawDefault(), new DrawHeatRegion("-core"){{ color = EclipsePal.heatGlow; pulse = 0.25f; }},
                new DrawHeatOutput(), new DrawHeatInput("-heat"));
            regionRotated1 = 1;
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return SulfuricAcidPlant.sulfuricAcidPlant;
    }

    @Override
    public Content menuAfter(){
        return GeothermalHeatTap.geothermalHeatTap;
    }
}
