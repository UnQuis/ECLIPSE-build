package eclipse.systems;

import arc.struct.*;
import arc.util.*;
import eclipse.content.machines.*;
import eclipse.content.machines.RecipeCrafter.*;
import mindustry.ctype.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.power.ConsumeGenerator.*;
import mindustry.world.blocks.production.*;
import mindustry.world.blocks.production.Drill.*;

/**
 * Items and liquids per second a machine makes and uses: a running building's actual rate (speed, overclock, power
 * and modules included), or a block's base rate for a recipe. Used by the production panel and the placement ratio hint.
 */
public class Rates{
    /** Adds what a building makes and uses per second right now; nothing while it is stopped. */
    public static void of(Building b, ObjectFloatMap<UnlockableContent> in, ObjectFloatMap<UnlockableContent> out){
        if(b instanceof RecipeBuild r){
            if(r.recipe == null || !r.shouldConsume() || r.efficiency <= 0f) return;
            machine(MachineIO.of(b.block, r.recipe), r.efficiency * r.timeScale() * RecipeCrafter.overclockSpeed[r.overclock], in, out);
        }else if(b instanceof GenericCrafter.GenericCrafterBuild g){
            if(!g.shouldConsume() || g.efficiency <= 0f) return;
            machine(MachineIO.of(b.block, null), g.efficiency * g.timeScale(), in, out);
        }else if(b instanceof DrillBuild d){
            if(d.dominantItem != null && d.efficiency > 0f) out.increment(d.dominantItem, 0f, d.lastDrillSpeed * 60f);
        }else if(b instanceof ConsumeGeneratorBuild g && g.productionEfficiency > 0f){
            MachineIO io = MachineIO.of(b.block, null);
            if(io == null) return;
            float k = g.timeScale();
            for(ItemStack s : io.in) in.increment(s.item, 0f, s.amount / io.seconds * k);
            //any fuel: what it is burning now
            if(io.itemFuel != null && b.items != null && b.items.first() != null) in.increment(b.items.first(), 0f, k / io.seconds);
            for(LiquidStack s : io.liqIn) in.increment(s.liquid, 0f, s.amount * 60f * g.efficiency * k);
        }
    }

    /** What a machine takes and makes per second at speed k (1 = base): items per craft over its time, liquids per tick. */
    public static void machine(@Nullable MachineIO io, float k, ObjectFloatMap<UnlockableContent> in, ObjectFloatMap<UnlockableContent> out){
        if(io == null) return;
        float crafts = k / io.seconds;
        for(ItemStack s : io.in) in.increment(s.item, 0f, s.amount * crafts);
        for(LiquidStack s : io.liqIn) in.increment(s.liquid, 0f, s.amount * 60f * k);
        for(ItemStack s : io.out) out.increment(s.item, 0f, s.amount * crafts);
        for(LiquidStack s : io.liqOut) out.increment(s.liquid, 0f, s.amount * 60f * k);
    }

    /** A building's base rates for what it is set to make (its recipe, or its fixed one); false if it isn't set up. */
    public static boolean base(Building b, ObjectFloatMap<UnlockableContent> in, ObjectFloatMap<UnlockableContent> out){
        if(b instanceof RecipeBuild r){
            if(r.recipe == null) return false;
            machine(MachineIO.of(b.block, r.recipe), RecipeCrafter.overclockSpeed[r.overclock], in, out);
            return true;
        }
        if(b.block instanceof GenericCrafter g && !(g instanceof RecipeCrafter)){
            machine(MachineIO.of(g, null), 1f, in, out);
            return true;
        }
        return false;
    }

    /** A block's base rates for a recipe that is about to be placed (null: its fixed recipe). */
    public static boolean base(Block b, @Nullable Recipe r, ObjectFloatMap<UnlockableContent> in, ObjectFloatMap<UnlockableContent> out){
        if(b instanceof RecipeCrafter){
            if(r == null) return false;
            machine(MachineIO.of(b, r), 1f, in, out);
            return true;
        }
        if(b instanceof GenericCrafter g){
            machine(MachineIO.of(g, null), 1f, in, out);
            return true;
        }
        return false;
    }
}
