package eclipse.content.machines.sulfuricacidplant;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.compositepress.*;
import eclipse.content.machines.distillationcolumn.*;
import eclipse.setup.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.heat.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.acids.Acids.*;
import static eclipse.content.materials.airgases.AirGases.*;
import static eclipse.content.materials.lead.Lead.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.petrochemicals.Petrochemicals.*;
import static eclipse.content.materials.water.Water.*;
import static mindustry.type.ItemStack.*;

public class SulfuricAcidPlant extends Machine{
    public static Block sulfuricAcidPlant;

    public SulfuricAcidPlant(){
        name = "Sulfuric Acid Plant";
        description = "Burns sulfur in oxygen and absorbs the gas in water to produce sulfuric acid.\nThe reaction gives off waste heat out of the front; recover it with a heat exchanger and boiler.";
        kind = Kind.chemical;
        wiki = """
            Burns sulfur in oxygen and absorbs it in water to make sulfuric acid. The reaction gives off waste heat out of the front: put a Heat Exchanger and an Industrial Boiler there to turn it into steam.
            """;
    }

    @Override
    public Block create(){
        return sulfuricAcidPlant = new HeatProducer("sulfuric-acid-plant"){{
            requirements(Category.crafting, with(leadPlate, 30, Items.titanium, 40, Items.metaglass, 50, Items.silicon, 30, pressureCasing, 10));
            size = 2;
            health = 320;
            rotateDraw = false;
            liquidCapacity = 30f;
            itemCapacity = 10;
            craftTime = 60f;
            heatOutput = 4f;
            consumeItem(sulfur, 1);
            consumeLiquids(LiquidStack.with(oxygen, 4f / 60f, purifiedWater, 4f / 60f));
            consumePower(0.5f);
            outputLiquid = new LiquidStack(sulfuricAcid, 8f / 60f);
            drawer = new DrawMulti(new DrawRegion("-bottom"), new DrawLiquidTile(sulfuricAcid, 3f),
                new DrawBubbles(Color.valueOf("fff4b0")){{ amount = 8; radius = 1f; spread = 2.4f; timeScl = 30f; }}, new DrawDefault(),
                new DrawGlowRegion("-flame"){{ color = EclipsePal.heatGlow; alpha = 0.9f; glowScale = 2f; glowIntensity = 0.5f; }}, new DrawHeatOutput());
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return DistillationColumn.distillationColumn;
    }

    @Override
    public Content menuAfter(){
        return CompositePress.compositePress;
    }
}
