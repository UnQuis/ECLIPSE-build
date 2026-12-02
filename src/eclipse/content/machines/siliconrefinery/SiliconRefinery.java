package eclipse.content.machines.siliconrefinery;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.production.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.acids.Acids.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static mindustry.type.ItemStack.*;

public class SiliconRefinery extends Machine{
    public static Block siliconRefinery;

    public SiliconRefinery(){
        name = "Silicon Refinery";
        description = "Purifies silicon to semiconductor grade with hydrochloric acid and hydrogen.";
        kind = Kind.electronics;
        wiki = """
            Purifies silicon to semiconductor grade with hydrochloric acid and hydrogen. Feeds the Chip Fabricator.
            """;
    }

    @Override
    public Block create(){
        return siliconRefinery = new GenericCrafter("silicon-refinery"){{
            requirements(Category.crafting, with(Items.lead, 60, Items.titanium, 40, Items.metaglass, 40, Items.silicon, 30, pressureCasing, 10, titaniumRod, 10));
            size = 2;
            health = 320;
            itemCapacity = 10;
            liquidCapacity = 30f;
            craftTime = 60f;
            consumeItem(Items.silicon, 2);
            consumeLiquids(LiquidStack.with(hydrochloricAcid, 3f / 60f, Liquids.hydrogen, 3f / 60f));
            consumePower(1.5f);
            outputItem = new ItemStack(highPuritySilicon, 1);
            craftEffect = Fx.smeltsmoke;
            drawer = new DrawMulti(new DrawRegion("-bottom"), new DrawLiquidTile(hydrochloricAcid, 3f),
                new DrawBubbles(Color.valueOf("fff8d0")){{ amount = 8; radius = 1f; spread = 3f; timeScl = 30f; }}, new DrawDefault(),
                new DrawGlowRegion("-rods"){{ color = Color.valueOf("ffb070"); alpha = 0.9f; glowScale = 6f; glowIntensity = 0.4f; }});
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.siliconSmelter;
    }

    @Override
    public Content menuAfter(){
        return Blocks.siliconSmelter;
    }
}
