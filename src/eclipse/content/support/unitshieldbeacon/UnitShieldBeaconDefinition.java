package eclipse.content.support.unitshieldbeacon;

import arc.graphics.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.aluminium.Aluminium.*;
import static eclipse.content.materials.cobalt.Cobalt.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.glass.Glass.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static mindustry.type.ItemStack.*;

public class UnitShieldBeaconDefinition extends BlockDefinition{
    public static Block unitShieldBeacon;

    public UnitShieldBeaconDefinition(){
        name = "Unit Shield Beacon";
        description = "Projects a field that shields friendly units (not buildings) from a shared, finite pool. Tops each unit up to 80 shield and takes it back when the unit leaves. Recharges with power, slower while the field is under fire.";
        wiki = """
            Shields friendly units (not buildings) in its field from a shared pool, up to 80 shield each. The shield it gave is taken back when a unit leaves. It recharges with power, slower while the field is under fire.
            """;
    }

    @Override
    public Block create(){
        return unitShieldBeacon = new UnitShieldBeacon("unit-shield-beacon"){{
            requirements(Category.effect, with(microchip, 20, aluminiumWire, 20, highPuritySilicon, 30, reinforcedGlass, 30, precisionComponent, 10, alnicoMagnet, 10));
            size = 3;
            health = 700;
            consumePower(3f);
            drawer = new DrawMulti(new DrawDefault(), new DrawRegion("-prongs", 0.6f, true),
                new DrawGlowRegion("-crystal"){{ color = Color.valueOf("8ae4ff"); alpha = 0.8f; glowScale = 6f; }});
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.forceProjector;
    }

    @Override
    public Content menuAfter(){
        return Blocks.forceProjector;
    }
}
