package eclipse.content.materials.lithium;

import arc.graphics.*;
import eclipse.content.materials.magnesium.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;

/** Lithium, extracted from brine. */
public class Lithium extends MaterialFamily{
    public static Item lithium;

    public Lithium(){
        text("lithium", "Lithium",
            "A light, reactive metal extracted from brine. Used in high-capacity batteries.", """
            A light, reactive metal precipitated from brine in the Lithium Extractor, so any map with water can supply it. Lithium Batteries and several late modules need it.
            """);
    }

    @Override
    public void create(){
        lithium = new Item("lithium", Color.valueOf("d9cfe9")){{
            flammability = 0.4f;
            explosiveness = 0.3f;
            cost = 1.2f;
        }};
    }

    @Override
    public void research(Research r){
        r.after(Items.titanium, lithium);
    }

    @Override
    public void menu(Menu m){
        m.after(Magnesium.magnesium, lithium);
    }
}
