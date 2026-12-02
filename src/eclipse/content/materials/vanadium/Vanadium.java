package eclipse.content.materials.vanadium;

import arc.graphics.*;
import eclipse.content.materials.molybdenum.*;
import eclipse.content.materials.nickel.*;
import eclipse.defs.*;
import mindustry.type.*;

/** Vanadium, separated from slag. */
public class Vanadium extends MaterialFamily{
    public static Item vanadium;

    public Vanadium(){
        text("vanadium", "Vanadium",
            "A metal recovered from slag. Its four oxidation states make it ideal for redox flow batteries.", """
            Recovered from slag and crushed scrap. Its main use is the electrolyte of the Vanadium Flow Battery, the largest battery; some late modules use it too.
            """);
    }

    @Override
    public void create(){
        vanadium = new Item("vanadium", Color.valueOf("7a5fa8")){{
            cost = 1.2f;
        }};
    }

    @Override
    public void research(Research r){
        r.after(Nickel.nickel, vanadium);
    }

    @Override
    public void menu(Menu m){
        m.after(Molybdenum.molybdenum, vanadium);
    }
}
