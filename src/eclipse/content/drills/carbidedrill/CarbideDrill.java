package eclipse.content.drills.carbidedrill;

import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.production.*;

import static eclipse.content.materials.EclipseItems.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static mindustry.type.ItemStack.*;

public class CarbideDrill extends BlockDefinition{
    public static Block carbideDrill;

    public CarbideDrill(){
        name = "Carbide Drill";
        description = "A drill with tungsten carbide bits. Out-mines the larger airblast drill, and hard ores slow it only half as much. Can be boosted with water.";
        wiki = """
            The airblast drill's speed in a 3x3 footprint, nearly twice a laser drill: it matches the 4x4 airblast drill on hard ores, and its carbide bits make hard ores (titanium, thorium, tungsten, aetherite) slow it only half as much as other drills. Water boosts it as much as the airblast drill. Needed for aetherite.
            """;
    }

    @Override
    public Block create(){
        return carbideDrill = new Drill("carbide-drill"){{
            requirements(Category.production, with(tungstenCarbide, 30, Items.titanium, 40, Items.silicon, 40, superalloyGear, 10, permanentMagnetMotor, 3, controlUnit, 5));
            size = 3;
            health = 600;
            tier = 4;
            //compact but fast: carbide bits cut hard ore easily (half the usual hardness penalty), water boost as strong as the airblast drill's
            drillTime = 170f; //about level with the 4x4 airblast drill
            hardnessDrillMultiplier = 25f;
            liquidBoostIntensity = 1.8f;
            hasPower = true;
            consumePower(2.2f);
            consumeLiquid(Liquids.water, 0.08f).boost();
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.laserDrill;
    }

    @Override
    public Content menuAfter(){
        return Blocks.blastDrill;
    }
}
