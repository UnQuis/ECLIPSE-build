package eclipse.content.materials.lead;

import arc.graphics.*;
import eclipse.content.materials.polymers.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;

/** Lead plate and the lead-acid cells made from it. */
public class Lead extends MaterialFamily{
    public static Item leadPlate, leadAcidCell;

    public Lead(){
        text("lead-plate", "Lead Plate",
            "Rolled lead sheet. The plates of lead-acid cells, and the lining of acid plants.", """
            Lead rolled flat in the Metal Press (tier I). Lead-acid cells are built round lead plates, and the Sulfuric Acid Plant is lined with them, as real lead chambers were.
            """);
        text("lead-acid-cell", "Lead-Acid Cell",
            "A rechargeable cell of lead plates in sulfuric acid, sealed in a polyethylene case. Building block of industrial energy storage.", """
            A rechargeable cell: lead plates, a polyethylene case and sulfuric acid. The Assembler makes it, and the Industrial Battery is built from it. A good first use for your sulfuric acid line.
            """);
    }

    @Override
    public void create(){
        leadPlate = new Item("lead-plate", Color.valueOf("8c7fa9")){{ cost = 0.6f; }};

        leadAcidCell = new Item("lead-acid-cell", Color.valueOf("7f9a63")){{
            explosiveness = 0.1f;
            cost = 1.5f;
        }};
    }

    @Override
    public void research(Research r){
        r.after(Polymers.polyethylene, leadAcidCell);
    }

    @Override
    public void menu(Menu m){
        m.after(Items.lead, leadPlate);
        m.after(Polymers.polymerCatalyst, leadAcidCell);
    }
}
