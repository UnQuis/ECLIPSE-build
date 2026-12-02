package eclipse.content.walls.superalloywalls;

import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.defense.*;

import static eclipse.content.materials.superalloy.Superalloy.*;
import static mindustry.type.ItemStack.*;

/** Superalloy walls: well above thorium, they cost a three-metal alloy. */
public class SuperalloyWalls extends ContentFamily{
    public static Block superalloyWall, superalloyWallLarge;

    public SuperalloyWalls(){
        text("superalloy-wall", "Superalloy Wall",
            "A very strong wall that also absorbs lasers.", """
            A very strong wall that also absorbs lasers.
            """);
        text("superalloy-wall-large", "Large Superalloy Wall",
            "A very strong wall that also absorbs lasers.\nSpans multiple tiles.", """
            A very strong large wall that also absorbs lasers.
            """);
    }

    @Override
    public void create(){
        superalloyWall = new Wall("superalloy-wall"){{
            requirements(Category.defense, with(superalloy, 6));
            health = 250 * 4; //well above a thorium wall: it costs a 3-ore alloy
            absorbLasers = true;
        }};

        superalloyWallLarge = new Wall("superalloy-wall-large"){{
            requirements(Category.defense, mult(superalloyWall.requirements, 4));
            size = 2;
            health = 250 * 4 * 4;
            absorbLasers = true;
        }};
    }

    @Override
    public void research(Research r){
        r.after(Blocks.thoriumWall, superalloyWall);
        r.after(superalloyWall, superalloyWallLarge);
    }

    @Override
    public void menu(Menu m){
        m.after(Blocks.thoriumWallLarge, superalloyWall);
        m.after(superalloyWall, superalloyWallLarge);
    }
}
