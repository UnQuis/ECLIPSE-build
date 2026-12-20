package eclipse.systems;

import eclipse.content.augments.*;
import eclipse.qol.production.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.defense.turrets.*;
import mindustry.world.blocks.environment.*;
import mindustry.world.consumers.*;

/** Whether a block makes or uses a material, read from the block itself: its jobs ({@link MachineIO}), consumers and ammo. */
public class MaterialUse{

    public static boolean makes(Block b, UnlockableContent mat){
        for(MachineIO job : MachineIO.jobs(b)) if(job.makes(mat)) return true;
        if(b instanceof OreBlock ore) return ore.itemDrop == mat;
        if(b instanceof ModuleAssembler a && mat instanceof AugmentModule m) return a.canMake(m);
        return false;
    }

    public static boolean uses(Block b, UnlockableContent mat){
        //every consumer, boosters too (a job leaves optional ones out)
        for(Consume cons : b.consumers){
            if(cons instanceof ConsumeItems ci && mat instanceof Item i && contains(ci.items, i)) return true;
            if(cons instanceof ConsumeLiquid cl && cl.liquid == mat) return true;
            if(cons instanceof ConsumeLiquids cls) for(LiquidStack s : cls.liquids) if(s.liquid == mat) return true;
            if(cons instanceof ConsumeItemFilter f && mat instanceof Item i && f.filter.get(i)) return true;
            if(cons instanceof ConsumeLiquidFilter f && mat instanceof Liquid l && f.filter.get(l)) return true;
        }
        for(MachineIO job : MachineIO.jobs(b)) if(job.needs(mat)) return true;
        if(b instanceof ItemTurret it && mat instanceof Item i && it.ammoTypes.containsKey(i)) return true;
        if(b instanceof LiquidTurret lt && mat instanceof Liquid l && lt.ammoTypes.containsKey(l)) return true;
        return false;
    }

    public static boolean contains(ItemStack[] stacks, Item item){
        for(ItemStack s : stacks) if(s.item == item) return true;
        return false;
    }
}
