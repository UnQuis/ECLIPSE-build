package eclipse.content.power.thermalstorage;

import eclipse.content.power.heatexchanger.*;
import eclipse.defs.*;
import eclipse.setup.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static mindustry.type.ItemStack.*;

public class ThermalStorageDefinition extends BlockDefinition{
    public static Block thermalStorage;

    public ThermalStorageDefinition(){
        name = "Thermal Storage";
        description = "Passes heat through like a heat exchanger and stores it. When the heaters stop, it keeps delivering heat until it runs empty.";
        wiki = """
            Passes heat through like an exchanger and stores it. When the heaters stop (for example when fuel runs out), it keeps the machine heated until its reservoir is empty.
            """;
    }

    @Override
    public Block create(){
        return thermalStorage = new ThermalStorage("thermal-storage"){{
            requirements(Category.crafting, with(Items.titanium, 40, Items.graphite, 40, Items.metaglass, 20, pressureCasing, 5, titaniumRod, 10));
            size = 2;
            health = 400;
            capacity = 600f;
            maxOutput = 20f;
            drawer = new DrawMulti(new DrawDefault(), new DrawHeatRegion("-core"){{ color = EclipsePal.heatGlow; pulse = 0.2f; }},
                new DrawHeatOutput(), new DrawHeatInput("-heat"));
            regionRotated1 = 1;
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return HeatExchanger.heatExchanger;
    }

    @Override
    public Content menuAfter(){
        return HeatExchanger.heatExchanger;
    }
}
