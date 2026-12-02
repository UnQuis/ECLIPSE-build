package eclipse.content.machines.platinumrefinery;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.aluminarefinery.*;
import eclipse.content.machines.pressurereactor.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.acids.Acids.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.platinum.Platinum.*;
import static eclipse.content.materials.polymers.Polymers.*;
import static mindustry.type.ItemStack.*;

public class PlatinumRefinery extends Machine{
    public static Block platinumRefinery;

    public PlatinumRefinery(){
        name = "Platinum Refinery";
        description = "Dissolves trace platinum out of scrap with aqua regia. Produces acidic waste.";
        kind = Kind.chemical;
        wiki = """
            Dissolves trace platinum out of scrap with aqua regia. Slow, but platinum anywhere. Its acidic waste must be neutralized.
            """;
    }

    @Override
    public Block create(){
        return platinumRefinery = new ChemicalReactor("platinum-refinery"){{
            requirements(Category.crafting, with(polyethylene, 40, Items.titanium, 50, Items.silicon, 40, Items.metaglass, 30, pressureCasing, 15));
            size = 2;
            health = 320;
            itemCapacity = 20;
            liquidCapacity = 30f;
            craftTime = 120f;
            consumeItems(with(Items.scrap, 4));
            consumeLiquid(aquaRegia, 4f / 60f);
            consumePower(1f);
            outputItem = new ItemStack(platinum, 1);
            outputLiquid = new LiquidStack(acidicWaste, 3f / 60f);
            craftEffect = Fx.smeltsmoke;
            drawer = new DrawMulti(new DrawRegion("-bottom"), new DrawLiquidTile(aquaRegia, 3f),
                new DrawBubbles(Color.valueOf("ffe0b0")){{ amount = 10; radius = 1f; spread = 3.5f; timeScl = 30f; }}, new DrawDefault());
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return PressureReactor.pressureReactor;
    }

    @Override
    public Content menuAfter(){
        return AluminaRefinery.aluminaRefinery;
    }
}
