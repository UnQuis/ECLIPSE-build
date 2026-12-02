package eclipse.content.walls.surgesuperalloywalls;

import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.defense.*;

import static eclipse.content.materials.surgesuperalloy.SurgeSuperalloy.*;
import static mindustry.type.ItemStack.*;

/** Surge superalloy walls: the strongest, and they arc lightning at attackers. */
public class SurgeSuperalloyWalls extends ContentFamily{
    public static Block surgeSuperalloyWall, surgeSuperalloyWallLarge;

    public SurgeSuperalloyWalls(){
        text("surge-superalloy-wall", "Surge Superalloy Wall",
            "An extremely strong wall that absorbs lasers and arcs lightning at attackers.", """
            An extremely strong wall that absorbs lasers and arcs lightning at attackers.
            """);
        text("surge-superalloy-wall-large", "Large Surge Superalloy Wall",
            "An extremely strong wall that absorbs lasers and arcs lightning at attackers.\nSpans multiple tiles.", """
            An extremely strong large wall that absorbs lasers and arcs lightning at attackers.
            """);
    }

    @Override
    public void create(){
        surgeSuperalloyWall = new Wall("surge-superalloy-wall"){{
            requirements(Category.defense, with(surgeSuperalloy, 6));
            health = 300 * 4;
            absorbLasers = true;
            lightningChance = 0.05f;
            lightningDamage = 30f;
        }};

        surgeSuperalloyWallLarge = new Wall("surge-superalloy-wall-large"){{
            requirements(Category.defense, mult(surgeSuperalloyWall.requirements, 4));
            size = 2;
            health = 300 * 4 * 4;
            absorbLasers = true;
            lightningChance = 0.05f;
            lightningDamage = 30f;
        }};
    }

    @Override
    public void research(Research r){
        r.after(Blocks.surgeWall, surgeSuperalloyWall);
        r.after(surgeSuperalloyWall, surgeSuperalloyWallLarge);
    }

    @Override
    public void menu(Menu m){
        m.after(Blocks.surgeWallLarge, surgeSuperalloyWall);
        m.after(surgeSuperalloyWall, surgeSuperalloyWallLarge);
    }
}
