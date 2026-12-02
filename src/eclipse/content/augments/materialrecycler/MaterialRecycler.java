package eclipse.content.augments.materialrecycler;

import eclipse.content.augments.*;
import eclipse.content.augments.AugmentModule.*;
import eclipse.content.machines.advancedmoduleassembler.*;
import eclipse.content.machines.basicmoduleassembler.*;
import eclipse.defs.*;
import java.util.*;
import mindustry.content.*;
import mindustry.type.*;

import static eclipse.content.augments.AugmentContent.*;
import static eclipse.content.materials.aluminium.Aluminium.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.nickel.Nickel.*;
import static mindustry.type.ItemStack.*;

public class MaterialRecycler extends ModuleFamily{
    public static AugmentModule materialRecycler1, materialRecycler2;

    public MaterialRecycler(){
        text("material-recycler-1", "Material Recycler I",
            "Collects 10% of the machine's consumed items as scrap, which the coupler outputs.");
        text("material-recycler-2", "Material Recycler II",
            "Collects 20% of the machine's consumed items as scrap, which the coupler outputs.");
        wiki = """
            Collects part of the machine's consumed items as scrap, which the coupler pushes out. Belt the scrap to an Ore Crusher.
            """;
    }

    @Override
    public void create(){
        materialRecycler1 = recycler(1, 0.10f, 0.2f, 360f, with(Items.silicon, 15, Items.lead, 20, Items.titanium, 10));
        materialRecycler2 = recycler(2, 0.20f, 0.4f, 600f, with(microchip, 6, aluminium, 10, nickel, 10));
    }

    @Override
    public void research(Research r){
        r.after(BasicModuleAssembler.basicModuleAssembler, materialRecycler1);
        r.after(AdvancedModuleAssembler.advancedModuleAssembler, materialRecycler2);
    }

    static AugmentModule recycler(int t, float fraction, float flatCost, float time, ItemStack[] inputs){
        return new AugmentModule("material-recycler-" + t, ModuleCategory.industrial){{
            tier = t;
            recycleFraction = fraction;
            flatPowerCost = flatCost;
            fit = itemConsumers;
            craftTime = time;
            recipe = inputs;
            cost = 1f + t;
        }};
    }
}
