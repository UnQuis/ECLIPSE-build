package eclipse.content.machines.modulerecyclingfacility;

import arc.graphics.*;
import eclipse.content.augments.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.aetheritemoduleforge.*;
import eclipse.content.machines.basicmoduleassembler.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static mindustry.type.ItemStack.*;

public class ModuleRecyclingFacility extends Machine{
    public static Block moduleRecycler;

    public ModuleRecyclingFacility(){
        name = "Module Recycling Facility";
        description = "Dismantles unwanted modules and recovers half of the materials used to make them.";
        kind = Kind.assembler;
        wiki = """
            Dismantles unwanted modules and returns half of their materials.
            """;
    }

    @Override
    public Block create(){
        return moduleRecycler = new ModuleRecycler("module-recycling-facility"){{
            requirements(Category.crafting, with(Items.copper, 60, Items.lead, 60, Items.silicon, 40, Items.graphite, 30, copperGear, 20, titaniumGear, 10));
            size = 2;
            drawer = new DrawMulti(new DrawDefault(), Animations.spin("-saw", 12f, -2.5f, 2.5f), new DrawGlowRegion(){{ color = Color.valueOf("8ae4ff"); }});
            health = 320;
            consumePower(1f);
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return BasicModuleAssembler.basicModuleAssembler;
    }

    @Override
    public Content menuAfter(){
        return AetheriteModuleForge.aetheriteForge;
    }
}
