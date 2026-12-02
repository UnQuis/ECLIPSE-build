package eclipse.content.machines.algaephotobioreactor;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.biomasscultivator.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.production.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.airgases.AirGases.*;
import static eclipse.content.materials.biology.Biology.*;
import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.petrochemicals.Petrochemicals.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static mindustry.type.ItemStack.*;

public class AlgaePhotobioreactor extends Machine{
    public static Block algaePhotobioreactor;

    public AlgaePhotobioreactor(){
        name = "Algae Photobioreactor";
        description = "Grows algae on water, carbon dioxide and fertilizer, producing biomass and releasing oxygen. A use for captured CO2.";
        kind = Kind.bio;
        wiki = """
            Grows algae on water, carbon dioxide and fertilizer, making biomass and oxygen. A use for captured CO2.
            """;
    }

    @Override
    public Block create(){
        return algaePhotobioreactor = new GenericCrafter("algae-photobioreactor"){{
            requirements(Category.production, with(Items.lead, 60, Items.metaglass, 60, Items.silicon, 40, Items.titanium, 30, titaniumRod, 10, copperGear, 10));
            size = 3;
            health = 500;
            liquidCapacity = 40f;
            itemCapacity = 10;
            craftTime = 90f;
            consumeItem(fertilizer, 1);
            consumeLiquids(LiquidStack.with(Liquids.water, 8f / 60f, carbonDioxide, 3f / 60f));
            consumePower(1f);
            outputItem = new ItemStack(biomass, 3);
            outputLiquid = new LiquidStack(oxygen, 3f / 60f);
            drawer = new DrawMulti(new DrawRegion("-bottom"), new DrawLiquidTile(Liquids.water, 4f),
                new DrawBubbles(Color.valueOf("7bd96a")){{ amount = 18; radius = 1.2f; spread = 7f; timeScl = 40f; }},
                new DrawDefault(),
                new DrawGlowRegion("-algae"){{ color = Color.valueOf("5fbf4a"); alpha = 0.55f; blending = Blending.normal; glowIntensity = 0.15f; glowScale = 25f; }},
                new DrawGlowRegion("-lights"){{ color = Color.valueOf("f0c8ff"); alpha = 0.9f; glowScale = 12f; glowIntensity = 0.3f; }});
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return BiomassCultivator.biomassCultivator;
    }

    @Override
    public Content menuAfter(){
        return BiomassCultivator.biomassCultivator;
    }
}
