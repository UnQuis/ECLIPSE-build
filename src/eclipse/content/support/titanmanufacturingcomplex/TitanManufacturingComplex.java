package eclipse.content.support.titanmanufacturingcomplex;

import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;

import static eclipse.content.materials.EclipseItems.*;
import static eclipse.content.materials.aetherite.Aetherite.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static eclipse.content.materials.surgesuperalloy.SurgeSuperalloy.*;
import static eclipse.content.units.dreadnought.Dreadnought.*;
import static mindustry.type.ItemStack.*;

public class TitanManufacturingComplex extends BlockDefinition{
    public static Block titanComplex;

    public TitanManufacturingComplex(){
        name = "Titan Manufacturing Complex";
        description = "Builds the Dreadnought. One per team: while your Dreadnought is alive, the complex pauses and uses nothing.";
        wiki = """
            Builds the Dreadnought. Only one Dreadnought per team: while it lives, the complex pauses and uses nothing.
            """;
    }

    @Override
    public Block create(){
        return titanComplex = new TitanComplex("titan-manufacturing-complex"){{
            requirements(Category.units, with(Items.plastanium, 500, Items.phaseFabric, 200, surgeSuperalloy, 300, superalloyFrame, 200,
                experimentalCore, 20, superconductingMotor, 20));
            size = 7;
            health = 12000;
            plans.add(new UnitPlan(dreadnought, 60f * 240f, with(Items.phaseFabric, 150, surgeSuperalloy, 200, tungstenCarbide, 400,
                superalloyFrame, 100, superconductor, 50, experimentalCore, 10)));
            consumePower(40f);
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.tetrativeReconstructor;
    }

    @Override
    public Content menuAfter(){
        return Blocks.tetrativeReconstructor;
    }
}
