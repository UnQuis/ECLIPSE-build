package eclipse.content.augments.augmentationcoupler;

import eclipse.content.augments.*;
import eclipse.defs.*;
import java.util.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;

import static eclipse.content.materials.copper.Copper.*;
import static mindustry.type.ItemStack.*;

public class AugmentationCouplerDefinition extends BlockDefinition{
    public static Block augmentationCoupler;

    public AugmentationCouplerDefinition(){
        name = "Augmentation Coupler";
        description = "Attaches one upgrade module to an adjacent machine, vanilla or ECLIPSE, without replacing it.\nConnects automatically if only one machine is adjacent; otherwise tap it and then tap the machine to upgrade.\nInsert a module like any item. Unloaders can take it out again.\nSeveral couplers can serve one machine; extra modules of the same kind count for half as much as the previous one.";
        wiki = """
            Attaches one module to an adjacent machine, vanilla or ECLIPSE. With one machine next to it, it connects by itself; otherwise tap the coupler, then the machine. Give it power. Hover over it to see what each module is doing.
            """;
    }

    @Override
    public Block create(){
        return augmentationCoupler = new AugmentationCoupler("augmentation-coupler"){{
            requirements(Category.effect, with(Items.copper, 30, Items.lead, 30, Items.silicon, 20, copperGear, 10));
            health = 120;
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.overdriveProjector;
    }

    @Override
    public Content menuAfter(){
        return Blocks.overdriveDome;
    }
}
