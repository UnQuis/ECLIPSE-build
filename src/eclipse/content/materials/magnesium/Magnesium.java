package eclipse.content.materials.magnesium;

import arc.graphics.*;
import eclipse.content.materials.aluminium.*;
import eclipse.defs.*;
import mindustry.type.*;

/** Magnesium, for the Kroll process. */
public class Magnesium extends MaterialFamily{
    public static Item magnesium;

    public Magnesium(){
        text("magnesium", "Magnesium",
            "A light metal won from brine. Reduces titanium chloride to titanium, and burns fiercely.", """
            Won from brine in the Electrolyzer, as in the Dow process: magnesium chloride from the brine is electrolysed molten (with hydrochloric acid; chlorine comes off). The Blast Furnace uses it to reduce titanium chloride to titanium (the Kroll process), and the Chemical Reactor mixes it with ammonium nitrate into pyratite, since magnesium is a classic incendiary.
            """);
    }

    @Override
    public void create(){
        magnesium = new Item("magnesium", Color.valueOf("d2d7dc")){{ cost = 1f; flammability = 0.6f; explosiveness = 0.2f; }};
    }

    @Override
    public void research(Research r){
    }

    @Override
    public void menu(Menu m){
        m.after(Aluminium.aluminiumWire, magnesium);
    }
}
