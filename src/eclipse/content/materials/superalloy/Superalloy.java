package eclipse.content.materials.superalloy;

import arc.graphics.*;
import eclipse.content.materials.lithium.*;
import eclipse.content.materials.nickel.*;
import eclipse.defs.*;
import mindustry.type.*;

/** Nickel-chromium-cobalt superalloy and its parts. */
public class Superalloy extends MaterialFamily{
    public static Item hotSuperalloy, superalloy, superalloyPlate, superalloyGear, superalloyFrame;

    public Superalloy(){
        text("hot-superalloy", "Hot Superalloy",
            "Superalloy fresh from the alloy furnace, still glowing. Cool it in a vacuum freezer before use.", """
            Superalloy straight from the Blast Furnace, too hot to use. Belt it to a Vacuum Freezer set to superalloy; it cools it with cryofluid into usable superalloy.
            """);
        text("superalloy", "Superalloy",
            "A nickel-chromium-cobalt alloy that keeps its strength in extreme heat.", """
            The backbone of ECLIPSE's mid and late game. The Blast Furnace melts nickel, chromium and cobalt into it, and needs heat from adjacent heaters to do so.

            Superalloy goes into frames, fuel rod cladding, strong walls, fast belts and many machines. Plan a dedicated line early.
            """);
        text("superalloy-plate", "Superalloy Plate",
            "Rolled superalloy sheet for hot, heavy machinery.", """
            Superalloy rolled flat in the Metal Press (tier III). Superalloy frames and the Fission Reactor are built from it.
            """);
        text("superalloy-gear", "Superalloy Gear",
            "A gear that keeps its strength under heavy load and heat.", """
            Pressed from superalloy in the Gear Press (tier III). For the hardest-working drives: the Carbide Drill and the Line Balancer.
            """);
        text("superalloy-frame", "Superalloy Frame",
            "A hot-formed superalloy machine frame for heavy, hot and high-pressure machinery.", """
            A heavy machine frame hot-formed from superalloy and titanium rods in the Blast Furnace (needs heat). Big, hot and high-pressure machinery is built on it.
            """);
    }

    @Override
    public void create(){
        hotSuperalloy = new Item("hot-superalloy", Color.valueOf("ff9a4a")){{
            cost = 1.6f;
        }};

        superalloy = new Item("superalloy", Color.valueOf("cdb98a")){{
            cost = 1.6f;
        }};

        superalloyPlate = new Item("superalloy-plate", Color.valueOf("cdb98a")){{ cost = 1.8f; }};

        superalloyGear = new Item("superalloy-gear", Color.valueOf("cdb98a")){{ cost = 1.8f; }};

        superalloyFrame = new Item("superalloy-frame", Color.valueOf("cdb98a")){{ cost = 2f; }};
    }

    @Override
    public void research(Research r){
        r.after(Nickel.nickel, superalloy);
        r.after(superalloy, superalloyFrame);
    }

    @Override
    public void menu(Menu m){
        m.after(Lithium.lithium, hotSuperalloy);
        m.after(hotSuperalloy, superalloy);
        m.after(superalloy, superalloyPlate);
        m.after(superalloyPlate, superalloyGear);
        m.after(superalloyGear, superalloyFrame);
    }
}
