package eclipse.content.machines.cryogeniccondenser;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.airseparationunit.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.production.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.airgases.AirGases.*;
import static eclipse.content.materials.glass.Glass.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static mindustry.type.ItemStack.*;

public class CryogenicCondenser extends Machine{
    public static Block cryogenicCondenser;

    public CryogenicCondenser(){
        name = "Cryogenic Condenser";
        description = "Condenses nitrogen gas into liquid nitrogen using cryofluid refrigeration.";
        kind = Kind.cryo;
        wiki = """
            Condenses nitrogen into liquid nitrogen using cryofluid. Runs faster on ice and snow.
            """;
    }

    @Override
    public Block create(){
        return cryogenicCondenser = new AttributeCrafter("cryogenic-condenser"){{
            attribute = Biomes.cold;
            baseEfficiency = 1f;
            boostScale = 0.15f;
            maxBoost = 0.5f;
            requirements(Category.crafting, with(Items.lead, 60, Items.titanium, 40, Items.silicon, 30, reinforcedGlass, 20, industrialBearing, 5, pressureCasing, 5));
            size = 2;
            health = 320;
            liquidCapacity = 30f;
            consumeLiquids(LiquidStack.with(Liquids.nitrogen, 6f / 60f, Liquids.cryofluid, 1f / 60f));
            consumePower(2f);
            outputLiquid = new LiquidStack(liquidNitrogen, 4f / 60f);
            drawer = new DrawMulti(new DrawRegion("-bottom"), new DrawLiquidTile(liquidNitrogen, 3f), new DrawDefault(),
                Animations.spin("-fan", 8f, -4.5f, 4.5f),
                new DrawParticles(){{ color = Color.valueOf("e8f6ff"); x = 0.5f; y = -1f; particles = 6; particleRad = 3f;
                    particleSize = 1f; particleLife = 80f; alpha = 0.45f; }});
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return AirSeparationUnit.airSeparationUnit;
    }

    @Override
    public Content menuAfter(){
        return AirSeparationUnit.airSeparationUnit;
    }
}
