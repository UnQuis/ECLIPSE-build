package eclipse.content.support.robotdispatchhub;

import arc.graphics.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static mindustry.type.ItemStack.*;

public class RobotDispatchHub extends BlockDefinition{
    public static Block robotHub;

    public RobotDispatchHub(){
        name = "Robot Dispatch Hub";
        description = "Home base for up to 4 ECLIPSE robots within 25 tiles. Robots built in the Air Factory sign in to the nearest hub with a free slot. Tap the hub to give each robot its job, then tap a building to pick it. Recharges docked robots with power, and turns titanium rods into repair charge.";
        wiki = """
            Home of up to 4 robots within 25 blocks. Robots from the Air Factory sign in by themselves; tap the hub to give each one its job, then tap a building to pick it. Docked robots recharge with power, and titanium rods become repair charge.
            """;
    }

    @Override
    public Block create(){
        return robotHub = new RobotHub("robot-dispatch-hub"){{
            requirements(Category.units, with(Items.titanium, 100, Items.silicon, 80, microchip, 20, controlUnit, 5, circuitBoard, 10, industrialBearing, 5));
            size = 3;
            health = 700;
            repairStock = titaniumRod;
            consumePower(2f);
            drawer = new DrawMulti(new DrawDefault(), new DrawRegion("-ring", 1.2f, true), new DrawGlowRegion(){{ color = Color.valueOf("84f490"); }});
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.airFactory;
    }

    @Override
    public Content menuAfter(){
        return Blocks.airFactory;
    }
}
