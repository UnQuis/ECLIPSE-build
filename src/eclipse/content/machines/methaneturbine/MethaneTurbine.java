package eclipse.content.machines.methaneturbine;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.distillationcolumn.*;
import eclipse.content.machines.hydrogenfuelcell.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.power.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.petrochemicals.Petrochemicals.*;
import static mindustry.type.ItemStack.*;

public class MethaneTurbine extends Machine{
    public static Block methaneTurbine;

    public MethaneTurbine(){
        name = "Methane Turbine";
        description = "Burns methane to generate a large amount of power. Exhaust leaves as flue gas; pipe it to a scrubber or gas separator, or it is vented.";
        kind = Kind.combustion;
        wiki = """
            Burns methane for a large amount of power. Pipe the flue gas to a scrubber or gas separator, or it is vented.
            """;
    }

    @Override
    public Block create(){
        return methaneTurbine = new ConsumeGenerator("methane-turbine"){{
            requirements(Category.power, with(Items.lead, 50, Items.titanium, 40, Items.silicon, 30, industrialBearing, 10, magnetWire, 20, rotor, 4));
            size = 2;
            health = 320;
            liquidCapacity = 20f;
            powerProduction = 6f; //360/s
            consumeLiquid(methane, 6f / 60f);
            outputLiquid = new LiquidStack(flueGas, 12f / 60f);
            generateEffect = Fx.generatespark;
            effectChance = 0.05f;
            drawer = new DrawMulti(new DrawDefault(), Animations.spin("-rotor", 8f, 1.5f, -0.5f), new DrawGlowRegion(){{ color = Color.valueOf("ff9a4a"); }});
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return DistillationColumn.distillationColumn;
    }

    @Override
    public Content menuAfter(){
        return HydrogenFuelCell.hydrogenFuelCell;
    }
}
