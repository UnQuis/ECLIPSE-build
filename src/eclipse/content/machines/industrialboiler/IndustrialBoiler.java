package eclipse.content.machines.industrialboiler;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.biofuelengine.*;
import eclipse.content.power.heatexchanger.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.production.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.glass.Glass.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.water.Water.*;
import static mindustry.type.ItemStack.*;

public class IndustrialBoiler extends Machine{
    public static Block industrialBoiler;

    public IndustrialBoiler(){
        name = "Industrial Boiler";
        description = "Boils purified water into steam using heat. More heat produces more steam.";
        kind = Kind.steam;
        wiki = """
            Boils purified water into steam with heat. More heat gives more steam. Pair it with Steam Turbines; a Fission Reactor is its best heat source.
            """;
    }

    @Override
    public Block create(){
        return industrialBoiler = new HeatCrafter("industrial-boiler"){{
            requirements(Category.power, with(reinforcedGlass, 30, Items.titanium, 60, pumpUnit, 2, Items.graphite, 40, pressureCasing, 15));
            size = 3;
            health = 650;
            liquidCapacity = 60f;
            heatRequirement = 10f;
            maxEfficiency = 10f; //up to 100 heat: a fission reactor (40) drives it at 4x, a breeder reactor (100) at 10x
            consumeLiquid(purifiedWater, 6f / 60f);
            outputLiquid = new LiquidStack(steam, 12f / 60f);
            drawer = new DrawMulti(new DrawRegion("-bottom"), new DrawLiquidTile(purifiedWater, 4f),
                new DrawBubbles(Color.white){{ amount = 20; radius = 1.5f; spread = 6f; timeScl = 20f; }},
                new DrawDefault(), new Animations.DrawMove("-needle"){{ pivotX = 9f; pivotY = -9.5f; swing = 40f; period = 120f; }}, new DrawHeatInput());
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return HeatExchanger.heatExchanger;
    }

    @Override
    public Content menuAfter(){
        return BiofuelEngine.biofuelEngine;
    }
}
