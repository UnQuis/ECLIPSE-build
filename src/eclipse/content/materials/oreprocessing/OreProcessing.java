package eclipse.content.materials.oreprocessing;

import arc.graphics.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;

/** The by-products of ore processing: crushed ore and industrial sludge. */
public class OreProcessing extends MaterialFamily{
    public static Item crushedOre, industrialSludge;

    public OreProcessing(){
        text("crushed-ore", "Crushed Ore",
            "Crushed scrap and rock. Washed into metals in the ore washer.", """
            Scrap and rock crushed in the Ore Crusher. Wash it in the Ore Washer to separate metals. This is the way to get ECLIPSE metals on any map.
            """);
        text("industrial-sludge", "Industrial Sludge",
            "Solids filtered out of wastewater. Burned down in a thermal waste processor to recover scrap and sand.", """
            Solids filtered out of wastewater. Burn it in the Thermal Waste Processor for scrap and sand, or let bacteria digest it into methane and fertilizer.
            """);
    }

    @Override
    public void create(){
        crushedOre = new Item("crushed-ore", Color.valueOf("8a7f72")){{ cost = 0.5f; }};

        industrialSludge = new Item("industrial-sludge", Color.valueOf("5c5140")){{
            cost = 0.5f;
        }};
    }

    @Override
    public void research(Research r){
        r.after(Items.scrap, crushedOre);
        r.after(Items.scrap, industrialSludge);
    }

    @Override
    public void menu(Menu m){
        m.after(Items.scrap, crushedOre);
        m.after(crushedOre, industrialSludge);
    }
}
