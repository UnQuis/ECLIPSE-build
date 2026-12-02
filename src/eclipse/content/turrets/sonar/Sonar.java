package eclipse.content.turrets.sonar;

import arc.graphics.*;
import eclipse.content.turrets.*;
import eclipse.content.turrets.jammer.*;
import eclipse.content.units.tide.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;

import static eclipse.content.materials.electronics.Electronics.*;
import static mindustry.type.ItemStack.*;

public class Sonar extends BlockDefinition{
    public static Block sonar;

    public Sonar(){
        name = "Sonar";
        description = "Pings every 2 seconds. Submerged submarines within 25 blocks are put on Sonar Contact for 3 seconds, so your turrets can target and hit them. Needs power.";
        wiki = """
            The answer to the Tide's submarines. Under water a sub cannot be seen or hit by anything but mines; on Sonar Contact it can be shot like any boat. Place Sonars along the coast near the water spawn, overlapping with your turrets' range. The nuclear Abyss never surfaces, so against it a Sonar is the only way to fight back besides mines.
            """;
    }

    @Override
    public Block create(){
        return sonar = new Jammer("sonar"){{
            requirements(Category.turret, with(Items.silicon, 60, Items.lead, 60, Items.metaglass, 40, circuitBoard, 4, emitter, 2));
            size = 2;
            health = 500;
            status = Tide.sonarContact;
            range = 200f;
            interval = 120f;
            duration = 180f;
            bossFactor = 1f;
            color = Color.valueOf("7fe0ff");
            consumePower(1.5f);
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return JammerDefinition.jammer;
    }

    @Override
    public Content menuAfter(){
        return JammerDefinition.jammer;
    }
}
