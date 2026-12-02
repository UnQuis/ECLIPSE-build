package eclipse.content.turrets.orbitalweaponsplatform;

import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;

import static eclipse.content.materials.aetherite.Aetherite.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.polymers.Polymers.*;
import static eclipse.content.materials.surgesuperalloy.SurgeSuperalloy.*;
import static mindustry.type.ItemStack.*;

public class OrbitalWeaponsPlatform extends BlockDefinition{
    public static Block orbitalPlatform;

    public OrbitalWeaponsPlatform(){
        name = "Orbital Weapons Platform";
        description = "Tap it, then tap any spot within 150 blocks to set a target. Charges for two minutes on power, then spends superconductors, aetherite and blast compound on one strike: a warning marks the target, and three seconds later everything enemy in a 10-block radius takes 3000 damage.";
        wiki = """
            Tap it, then tap a spot within 150 blocks. It charges for two minutes, then spends superconductors, aetherite and blast compound on one strike: a red warning marks the target, and three seconds later all enemies within 10 blocks take 3000 damage. Your own buildings are safe.
            """;
    }

    @Override
    public Block create(){
        return orbitalPlatform = new OrbitalPlatform("orbital-weapons-platform"){{
            requirements(Category.turret, with(Items.phaseFabric, 200, surgeSuperalloy, 300, carbonComposite, 150, experimentalCore, 15, aetherite, 100, emitter, 20));
            size = 5;
            health = 6000;
            consumePower(25f);
            consumeItems(with(superconductor, 10, aetherite, 5, Items.blastCompound, 40));
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.foreshadow;
    }

    @Override
    public Content menuAfter(){
        return Blocks.foreshadow;
    }
}
