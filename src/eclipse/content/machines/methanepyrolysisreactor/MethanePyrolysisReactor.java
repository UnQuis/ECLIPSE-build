package eclipse.content.machines.methanepyrolysisreactor;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.setup.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.production.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.petrochemicals.Petrochemicals.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static mindustry.type.ItemStack.*;

public class MethanePyrolysisReactor extends Machine{
    public static Block methanePyrolysisReactor;

    public MethanePyrolysisReactor(){
        name = "Methane Pyrolysis Reactor";
        description = "Cracks methane into graphite and hydrogen with heat. Graphite without coal, with hydrogen to spare.";
        kind = Kind.furnace;
        wiki = """
            Cracks methane into graphite and hydrogen with heat: graphite without coal, plus hydrogen for chemistry.
            """;
    }

    @Override
    public Block create(){
        return methanePyrolysisReactor = new HeatCrafter("methane-pyrolysis-reactor"){{
            requirements(Category.crafting, with(Items.titanium, 60, Items.graphite, 40, Items.metaglass, 40, pressureCasing, 10, titaniumRod, 10));
            size = 3;
            health = 650;
            itemCapacity = 10;
            liquidCapacity = 30f;
            craftTime = 60f;
            heatRequirement = 10f;
            maxEfficiency = 2f;
            consumeLiquid(methane, 6f / 60f);
            consumePower(0.5f);
            outputItem = new ItemStack(Items.graphite, 2);
            outputLiquid = new LiquidStack(Liquids.hydrogen, 8f / 60f);
            craftEffect = Fx.smeltsmoke;
            drawer = new DrawMulti(new DrawDefault(),
                new DrawParticles(){{ color = Color.valueOf("ffb060"); x = -0.5f; y = -0.5f; particles = 14; particleRad = 3.6f;
                    particleSize = 0.9f; particleLife = 50f; reverse = true; alpha = 0.8f; }},
                Animations.spin("-fan", 8f, 8f, 8.5f), Animations.spin("-fan", 8f, 10f, 6.5f), Animations.spin("-fan", 8f, 8f, 4.5f),
                new DrawGlowRegion(){{ color = EclipsePal.heatGlow; }}, new DrawHeatInput());
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.graphitePress;
    }

    @Override
    public Content menuAfter(){
        return Blocks.multiPress;
    }
}
