package eclipse.content.power.industrialbattery;

import eclipse.content.machines.sulfuricacidplant.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.power.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.lead.Lead.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static mindustry.type.ItemStack.*;

public class IndustrialBattery extends BlockDefinition{
    public static Block industrialBattery;

    public IndustrialBattery(){
        name = "Industrial Battery";
        description = "A bank of lead-acid cells. Stores far more power per tile than a large battery.";
        wiki = """
            A bank of lead-acid cells. Stores far more power per tile than a large battery.
            """;
    }

    @Override
    public Block create(){
        return industrialBattery = new Battery("industrial-battery"){{
            requirements(Category.power, with(leadAcidCell, 20, Items.lead, 40, Items.titanium, 20, Items.silicon, 10, titaniumRod, 5, insulatedCable, 10));
            size = 2;
            health = 400;
            consumePowerBuffered(25000f);
            baseExplosiveness = 3f;
            drawer = new DrawMulti(new DrawDefault(), new DrawPower());
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return SulfuricAcidPlant.sulfuricAcidPlant;
    }

    @Override
    public Content menuAfter(){
        return Blocks.batteryLarge;
    }
}
