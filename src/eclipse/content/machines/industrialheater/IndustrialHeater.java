package eclipse.content.machines.industrialheater;

import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.distillationcolumn.*;
import eclipse.setup.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.heat.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.petrochemicals.Petrochemicals.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static mindustry.type.ItemStack.*;

public class IndustrialHeater extends Machine{
    public static Block industrialHeater;

    public IndustrialHeater(){
        name = "Industrial Heater";
        description = "Burns methane to produce heat. Outputs heat in the direction it faces. Exhaust leaves as flue gas; pipe it away to use it, or it is vented.";
        kind = Kind.combustion;
        wiki = """
            Burns methane into heat and sends it out of the side it faces. Its flue gas is vented unless you pipe it away.
            """;
    }

    @Override
    public Block create(){
        return industrialHeater = new HeatProducer("industrial-heater"){{
            requirements(Category.crafting, with(Items.lead, 40, Items.graphite, 30, Items.silicon, 20, Items.metaglass, 20, titaniumRod, 5));
            size = 2;
            health = 300;
            liquidCapacity = 20f;
            heatOutput = 5f;
            consumeLiquid(methane, 5f / 60f); //70 power per methane through a boiler: below the Combined-Cycle Turbine
            outputLiquid = new LiquidStack(flueGas, 10f / 60f);
            ignoreLiquidFullness = true;
            drawer = new DrawMulti(new DrawDefault(),
                new DrawGlowRegion("-flame"){{ color = EclipsePal.heatGlow; alpha = 0.9f; glowScale = 2f; glowIntensity = 0.5f; }},
                new DrawHeatOutput());
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return DistillationColumn.distillationColumn;
    }

    @Override
    public Content menuAfter(){
        return DistillationColumn.distillationColumn;
    }
}
