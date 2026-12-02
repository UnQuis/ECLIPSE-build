package eclipse.setup;

import arc.struct.*;
import mindustry.content.*;
import mindustry.type.*;
import mindustry.world.*;

import static eclipse.content.materials.EclipseItems.*;
import static eclipse.content.materials.cobalt.Cobalt.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static mindustry.type.ItemStack.*;

/**
 * Components in the build costs of a few late vanilla buildings. Research costs stay vanilla, so the campaign can't
 * soft-lock. Each component's producer only needs earlier components to build (checked by the test).
 */
public class VanillaCosts{
    public static void load(){
        addCost(Blocks.laserDrill, industrialBearing, 10);
        addCost(Blocks.blastDrill, industrialBearing, 20, titaniumGear, 20);
        addCost(Blocks.thoriumReactor, pressureCasing, 20, superalloyFrame, 10);
        addCost(Blocks.impactReactor, superalloyFrame, 20, experimentalCore, 10, alnicoMagnet, 20);
        addCost(Blocks.largeSolarPanel, precisionComponent, 5);
    }

    static void addCost(Block block, Object... extra){
        Seq<ItemStack> cost = new Seq<>(block.requirements);
        cost.addAll(with(extra));
        block.requirements = cost.toArray(ItemStack.class);
    }
}
