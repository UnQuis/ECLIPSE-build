package eclipse.content.walls.compositewalls;

import eclipse.content.machines.compositepress.*;
import eclipse.content.walls.superalloywalls.*;
import eclipse.defs.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.defense.*;

import static eclipse.content.materials.polymers.Polymers.*;
import static mindustry.type.ItemStack.*;

/** Carbon composite walls: light and strong, and they deflect some bullets. */
public class CompositeWalls extends ContentFamily{
    public static Block compositeWall, compositeWallLarge;

    public CompositeWalls(){
        text("composite-wall", "Composite Wall",
            "A carbon composite wall. Stronger than superalloy, and sometimes deflects bullets.", """
            A carbon composite wall, stronger than superalloy, that sometimes deflects bullets.
            """);
        text("composite-wall-large", "Large Composite Wall",
            "A large carbon composite wall. Stronger than superalloy, and sometimes deflects bullets.", """
            A large carbon composite wall that sometimes deflects bullets.
            """);
    }

    @Override
    public void create(){
        compositeWall = new Wall("composite-wall"){{
            requirements(Category.defense, with(carbonComposite, 5));
            health = 275 * 4; //kept above the Superalloy Wall
            chanceDeflect = 5f;
            absorbLasers = true;
        }};

        compositeWallLarge = new Wall("composite-wall-large"){{
            requirements(Category.defense, mult(compositeWall.requirements, 4));
            size = 2;
            health = 275 * 4 * 4;
            chanceDeflect = 5f;
            absorbLasers = true;
        }};
    }

    @Override
    public void research(Research r){
        r.after(CompositePress.compositePress, compositeWall);
        r.after(compositeWall, compositeWallLarge);
    }

    @Override
    public void menu(Menu m){
        m.after(SuperalloyWalls.superalloyWallLarge, compositeWall);
        m.after(compositeWall, compositeWallLarge);
    }
}
