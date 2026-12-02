package eclipse.content.materials.copper;

import arc.graphics.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;

/** Copper parts: gears, wire, magnet wire, cable, plate and foil. */
public class Copper extends MaterialFamily{
    public static Item copperGear, copperWire, magnetWire, insulatedCable, copperPlate, copperFoil;

    public Copper(){
        text("copper-gear", "Copper Gear",
            "Pressed from copper. Moving parts for basic machinery, pumps, sorters and tier I modules.", """
            The first mechanical component, pressed from copper in the Gear Press. Cheap and needed everywhere early: basic machines, sorters, pumps and tier I modules.
            """);
        text("copper-wire", "Copper Wire",
            "Drawn copper wire. Used in electrical machinery, heaters and batteries.", """
            Drawn copper from the Extruder. Electrical machines, heaters, batteries and the superconductor synthesis use it.
            """);
        text("magnet-wire", "Magnet Wire",
            "Copper wire enamelled with epoxy. The windings of motors and generators.", """
            Copper wire coated with epoxy enamel in the Extruder (tier III), so the turns of a winding cannot short. Permanent-magnet motors and the generator of the Methane Turbine are wound with it.
            """);
        text("insulated-cable", "Insulated Cable",
            "Copper wire in synthetic rubber. Carries heavy current safely.", """
            Copper wire sheathed in synthetic rubber in the Circuit Assembler (tier III). Industrial batteries and the Jammer are wired with it.
            """);
        text("copper-plate", "Copper Plate",
            "Rolled copper sheet. Rolled on into copper foil; used in early chemical machines.", """
            Copper rolled flat in the Metal Press (tier I). Rolled thinner it becomes copper foil; the Water Treatment Plant is built from it.
            """);
        text("copper-foil", "Copper Foil",
            "Thin copper sheet. Clads circuit boards and collects current in lithium batteries.", """
            Copper plate rolled thin in the Metal Press (tier I). Circuit boards are copper foil on polyethylene, and lithium batteries use it as the anode current collector, as real ones do.
            """);
    }

    @Override
    public void create(){
        copperGear = new Item("copper-gear", Color.valueOf("d99d73")){{ cost = 0.6f; }};

        copperWire = new Item("copper-wire", Color.valueOf("e8a070")){{ cost = 0.5f; }};

        magnetWire = new Item("magnet-wire", Color.valueOf("c4703a")){{ cost = 1f; }};

        insulatedCable = new Item("insulated-cable", Color.valueOf("33333b")){{ cost = 1f; }};

        copperPlate = new Item("copper-plate", Color.valueOf("d99d73")){{ cost = 0.6f; }};

        copperFoil = new Item("copper-foil", Color.valueOf("e8a070")){{ cost = 0.6f; }};
    }

    @Override
    public void research(Research r){
        r.after(Items.copper, copperGear);
        r.after(copperGear, copperWire);
    }

    @Override
    public void menu(Menu m){
        m.after(Items.copper, copperGear);
        m.after(copperGear, copperWire);
        m.after(copperWire, magnetWire);
        m.after(magnetWire, insulatedCable);
        m.after(insulatedCable, copperPlate);
        m.after(copperPlate, copperFoil);
    }
}
