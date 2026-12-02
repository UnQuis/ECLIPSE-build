package eclipse.content.machines.distillationcolumn;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.watertreatmentplant.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.production.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.petrochemicals.Petrochemicals.*;
import static mindustry.type.ItemStack.*;

public class DistillationColumn extends Machine{
    public static Block distillationColumn;

    public DistillationColumn(){
        name = "Distillation Column";
        description = "Separates crude oil into fractions and cokes the residue into petroleum coke. Recovers sulfur from the sour gas.\nNaphtha exits the left side, methane the right side, diesel the front.";
        kind = Kind.chemical;
        wiki = """
            Separates crude oil: naphtha leaves the left side, methane (refinery gas) the right side and diesel the front; the heavy residue is coked into petroleum coke, and sulfur is recovered from the sour gas (in a real refinery by hydrodesulfurization and a Claus unit; here folded into the column). This is where the oil route to plastics, fuel, graphite and acid starts.
            """;
    }

    @Override
    public Block create(){
        return distillationColumn = new GenericCrafter("distillation-column"){{
            requirements(Category.crafting, with(Items.lead, 100, Items.metaglass, 60, Items.titanium, 60, Items.silicon, 40, pressureCasing, 10, pumpUnit, 2));
            size = 3;
            health = 700;
            rotate = true;
            rotateDraw = false;
            liquidCapacity = 50f;
            itemCapacity = 10;
            craftTime = 60f;
            consumeLiquid(Liquids.oil, 12f / 60f);
            consumePower(1f);
            outputLiquids = LiquidStack.with(naphtha, 6f / 60f, methane, 4f / 60f, diesel, 3f / 60f);
            liquidOutputDirections = new int[]{1, 3, 0};
            outputItems = with(sulfur, 1, petroleumCoke, 1);
            drawer = new DrawMulti(new DrawRegion("-bottom"), new DrawLiquidTile(Liquids.oil, 4f),
                new DrawBubbles(Color.valueOf("8a8a8a")){{ amount = 10; radius = 1.6f; spread = 4f; timeScl = 40f; }},
                new DrawDefault(), new DrawLiquidOutputs());
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return WaterTreatmentPlant.waterTreatmentPlant;
    }

    @Override
    public Content menuAfter(){
        return Blocks.plastaniumCompressor;
    }
}
