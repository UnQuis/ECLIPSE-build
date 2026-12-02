package eclipse.content.machines.steamcracker;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.industrialheater.*;
import eclipse.content.power.thermalstorage.*;
import eclipse.setup.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.production.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.petrochemicals.Petrochemicals.*;
import static eclipse.content.materials.water.Water.*;
import static mindustry.type.ItemStack.*;

public class SteamCracker extends Machine{
    public static Block steamCracker;

    public SteamCracker(){
        name = "Steam Cracker";
        description = "Cracks naphtha into ethylene with steam. Requires heat from adjacent heaters.";
        kind = Kind.steam;
        wiki = """
            Cracks naphtha into ethylene with steam. It also needs heat: point an Industrial Heater or Electric Heater at it.
            """;
    }

    @Override
    public Block create(){
        return steamCracker = new HeatCrafter("steam-cracker"){{
            requirements(Category.crafting, with(Items.lead, 80, Items.metaglass, 40, Items.titanium, 80, Items.silicon, 60, pressureCasing, 10, industrialBearing, 5));
            size = 3;
            health = 700;
            liquidCapacity = 40f;
            heatRequirement = 10f;
            maxEfficiency = 2f;
            consumeLiquids(LiquidStack.with(naphtha, 6f / 60f, purifiedWater, 2f / 60f));
            outputLiquid = new LiquidStack(ethylene, 5f / 60f);
            drawer = new DrawMulti(new DrawRegion("-bottom"), new DrawLiquidTile(naphtha, 4f),
                new DrawBubbles(Color.valueOf("f3e0b8")){{ amount = 14; radius = 1.4f; spread = 5f; timeScl = 25f; }},
                new DrawDefault(), new DrawGlowRegion("-flame"){{ color = EclipsePal.heatGlow; alpha = 0.9f; glowScale = 2.5f; glowIntensity = 0.6f; }},
                new DrawHeatInput());
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return IndustrialHeater.industrialHeater;
    }

    @Override
    public Content menuAfter(){
        return ThermalStorageDefinition.thermalStorage;
    }
}
