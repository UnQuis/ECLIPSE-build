package eclipse.content.machines.watertreatmentplant;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.coolingtower.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.production.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.water.Water.*;
import static mindustry.type.ItemStack.*;

public class WaterTreatmentPlant extends Machine{
    public static Block waterTreatmentPlant;

    public WaterTreatmentPlant(){
        name = "Water Treatment Plant";
        description = "Filters water into purified water. Rejected salts leave as brine.\nPurified water exits the left side, brine exits the right side.";
        kind = Kind.chemical;
        wiki = """
            The root of the chemical industry. Feed it water (and power): purified water comes out of the left side, brine out of the right.
            Both outputs must be able to leave, or the plant stops: send brine to a Electrolyzer or Lithium Extractor.
            """;
    }

    @Override
    public Block create(){
        return waterTreatmentPlant = new GenericCrafter("water-treatment-plant"){{
            requirements(Category.crafting, with(copperPlate, 30, Items.lead, 50, Items.metaglass, 40, Items.graphite, 25, copperGear, 10));
            size = 2;
            health = 320;
            rotate = true;
            rotateDraw = false;
            liquidCapacity = 30f;
            consumeLiquid(Liquids.water, 18f / 60f);
            consumePower(0.5f);
            outputLiquids = LiquidStack.with(purifiedWater, 13f / 60f, brine, 5f / 60f);
            liquidOutputDirections = new int[]{1, 3};
            drawer = new DrawMulti(new DrawRegion("-bottom"), new DrawLiquidTile(purifiedWater, 3f),
                new DrawBubbles(Color.white){{ amount = 10; radius = 0.9f; spread = 4f; timeScl = 35f; }}, new DrawDefault(),
                Animations.spin("-pump", 6f, -5.5f, 0f), new DrawLiquidOutputs());
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.mechanicalPump;
    }

    @Override
    public Content menuAfter(){
        return CoolingTower.coolingTower;
    }
}
