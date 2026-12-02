package eclipse.content.materials.surgesuperalloy;

import arc.graphics.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;

/** Surge superalloy, hot and cooled. */
public class SurgeSuperalloy extends MaterialFamily{
    public static Item hotSurgeSuperalloy, surgeSuperalloy;

    public SurgeSuperalloy(){
        text("hot-surge-superalloy", "Hot Surge Superalloy",
            "Surge superalloy fresh from the arc furnace, still crackling. Cool it in a vacuum freezer before use.", """
            Surge superalloy straight from the Electric Furnace, too hot to use. Belt it to a Vacuum Freezer set to surge superalloy; cooling it needs tier V power.
            """);
        text("surge-superalloy", "Surge Superalloy",
            "Surge alloy bonded into a superalloy matrix in an electric arc. Immensely strong and still crackles with stored charge.", """
            Surge alloy bonded into superalloy in the Electric Furnace. One of the strongest materials in the game: endgame walls, experimental cores, the titan and the orbital platform use it.
            """);
    }

    @Override
    public void create(){
        hotSurgeSuperalloy = new Item("hot-surge-superalloy", Color.valueOf("ffc04a")){{
            cost = 2f;
            charge = 0.5f;
        }};

        surgeSuperalloy = new Item("surge-superalloy", Color.valueOf("f2c45a")){{
            cost = 2f;
            charge = 0.5f;
        }};
    }

    @Override
    public void research(Research r){
        r.after(Items.surgeAlloy, surgeSuperalloy);
    }

    @Override
    public void menu(Menu m){
        m.after(Items.surgeAlloy, hotSurgeSuperalloy);
        m.after(hotSurgeSuperalloy, surgeSuperalloy);
    }
}
