package eclipse.content.machines.fissionreactor;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.heat.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.nuclear.Nuclear.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static eclipse.content.materials.tungsten.Tungsten.*;
import static mindustry.type.ItemStack.*;

public class FissionReactor extends Machine{
    public static Block fissionReactor;

    public FissionReactor(){
        name = "Fission Reactor";
        description = "Burns thorium fuel rods to produce an enormous amount of heat out of the front. Pair it with an industrial boiler and steam turbines.\nLeaves spent fuel rods behind.";
        kind = Kind.reactor;
        wiki = """
            Burns thorium fuel rods into an enormous amount of heat out of the front. Put an Industrial Boiler there, with Steam Turbines after it. Remove its spent fuel rods and reprocess them.
            """;
    }

    @Override
    public Block create(){
        return fissionReactor = new HeatProducer("fission-reactor"){{
            requirements(Category.power, with(Items.lead, 200, Items.thorium, 80, superalloyFrame, 30, pressureCasing, 30, tungstenPlate, 20, controlUnit, 10));
            size = 3;
            health = 1400;
            itemCapacity = 10;
            craftTime = 600f;
            heatOutput = 40f;
            warmupRate = 0.05f;
            consumeItem(thoriumFuelRod, 1);
            outputItem = new ItemStack(spentFuelRod, 1);
            drawer = new DrawMulti(new DrawDefault(), new DrawGlowRegion("-core"){{ color = Color.valueOf("ff7ad1"); glowScale = 8f; }},
                new DrawRegion("-bridge", 0.3f, true), new DrawHeatOutput());
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.thoriumReactor;
    }

    @Override
    public Content menuAfter(){
        return Blocks.thoriumReactor;
    }
}
