package eclipse.content.machines.advancedmoduleassembler;

import arc.graphics.*;
import eclipse.content.augments.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.basicmoduleassembler.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static mindustry.type.ItemStack.*;

public class AdvancedModuleAssembler extends Machine{
    public static Block advancedModuleAssembler;

    public AdvancedModuleAssembler(){
        name = "Advanced Module Assembler";
        description = "Builds tier II and III upgrade modules. Select the module to build.";
        kind = Kind.assembler;
        wiki = """
            Builds tier II and III modules. Tap it to choose the module.
            """;
    }

    @Override
    public Block create(){
        return advancedModuleAssembler = new ModuleAssembler("advanced-module-assembler"){{
            requirements(Category.crafting, with(Items.titanium, 80, Items.silicon, 80, microchip, 30, industrialBearing, 10, precisionComponent, 10, controlUnit, 5));
            size = 3;
            health = 700;
            minTier = 2;
            maxTier = 3;
            consumePower(3f);
            drawer = new DrawMulti(new DrawDefault(), new DrawGlowRegion(){{ color = Color.valueOf("8ae4ff"); }},
                new Animations.DrawMove("-head-a"){{ slideX = 5f; period = 100f; }}, new Animations.DrawMove("-head-b"){{ slideX = -5f; period = 100f; }});
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return BasicModuleAssembler.basicModuleAssembler;
    }

    @Override
    public Content menuAfter(){
        return BasicModuleAssembler.basicModuleAssembler;
    }
}
