package eclipse.content.machines.combinedcycleturbine;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.methaneturbine.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.petrochemicals.Petrochemicals.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static mindustry.type.ItemStack.*;

public class CombinedCycleTurbineDefinition extends Machine{
    public static Block combinedCycleTurbine;

    public CombinedCycleTurbineDefinition(){
        name = "Combined-Cycle Turbine";
        description = "A large gas turbine: more power per methane than the Methane Turbine. Its hot exhaust also gives heat out of the front; put an Industrial Boiler there for even more power. Pipe the flue gas away, or it is vented.";
        kind = Kind.combustion;
        wiki = """
            Burns methane for 2,400 power/s, twice the Methane Turbine's power per methane. The exhaust is still hot: 10 heat leaves the front (rotate it to aim), enough for an Industrial Boiler and one Steam Turbine, another 700/s. Pipe the flue gas to a scrubber or gas separator, or it is vented.
            """;
    }

    @Override
    public Block create(){
        return combinedCycleTurbine = new CombinedCycleTurbine("combined-cycle-turbine"){{
            requirements(Category.power, with(Items.titanium, 200, superalloyFrame, 20, pressureCasing, 20, industrialBearing, 20, rotor, 10, permanentMagnetMotor, 6));
            size = 4;
            health = 1100;
            liquidCapacity = 80f;
            powerProduction = 40f; //2400/s
            heatOutput = 10f; //drives one Industrial Boiler -> one Steam Turbine (+700/s)
            consumeLiquid(methane, 20f / 60f); //120 power per methane: twice the Methane Turbine, beating heater + boiler (70)
            outputLiquid = new LiquidStack(flueGas, 23f / 60f);
            generateEffect = Fx.generatespark;
            effectChance = 0.08f;
            drawer = new DrawMulti(new DrawDefault(), Animations.spin("-rotor", 8f, 2f, 0f),
                new DrawGlowRegion("-flame"){{ color = Color.valueOf("ff9a4a"); alpha = 0.9f; glowScale = 2f; glowIntensity = 0.5f; }}, new DrawHeatOutput());
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return MethaneTurbine.methaneTurbine;
    }

    @Override
    public Content menuAfter(){
        return MethaneTurbine.methaneTurbine;
    }
}
