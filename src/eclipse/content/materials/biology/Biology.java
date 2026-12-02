package eclipse.content.materials.biology;

import arc.graphics.*;
import eclipse.content.materials.petrochemicals.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;

/** Biology: biomass, fertilizer, enzymes and biofuel. */
public class Biology extends MaterialFamily{
    public static Item biomass, fertilizer, enzymeExtract;
    public static Liquid biofuel;

    public Biology(){
        text("biomass", "Biomass",
            "Plant and algae matter. Fermented into biofuel, processed into enzymes, or burned in combustion generators.", """
            Plant and algae matter from the Biomass Cultivator or the Algae Photobioreactor. Ferment it into biofuel, extract enzymes from it, or digest it into methane and fertilizer.
            """);
        text("fertilizer", "Fertilizer",
            "Ammonium sulfate granules, or digestate from sludge. Feeds biomass cultivators.", """
            Feeds the biomass growers. Make it from ammonia and sulfuric acid in the Chemical Reactor, or as digestate from the Anaerobic Digester.
            """);
        text("enzyme-extract", "Enzyme Extract",
            "Biological catalysts extracted from biomass and spores. Doubles the speed of the biochemical fermenter.", """
            Biological catalysts from biomass and spore pods. Keep some in the Biochemical Fermenter and it works twice as fast; it is used up slowly.
            """);
        text("biofuel", "Biofuel",
            "Ethanol fermented from biomass. Burned in biofuel engines for power.", """
            Ethanol fermented from biomass. Burn it in Biofuel Engines for power: a renewable alternative to oil.
            """);
    }

    @Override
    public void create(){
        //burns in vanilla combustion generators
        biomass = new Item("biomass", Color.valueOf("6fae4a")){{
            flammability = 0.8f;
            cost = 0.6f;
        }};

        fertilizer = new Item("fertilizer", Color.valueOf("e8e2c8")){{
            cost = 0.8f;
        }};

        enzymeExtract = new Item("enzyme-extract", Color.valueOf("e86fd0")){{
            cost = 1.4f;
        }};

        biofuel = new Liquid("biofuel", Color.valueOf("f0e6a0")){{
            flammability = 1f;
            explosiveness = 0.4f;
            coolant = false;
        }};
    }

    @Override
    public void research(Research r){
        r.after(Items.sporePod, biomass);
        r.after(biomass, fertilizer);
        r.after(biomass, enzymeExtract);
        r.after(biomass, biofuel);
    }

    @Override
    public void menu(Menu m){
        m.after(Items.sporePod, biomass);
        m.after(biomass, fertilizer);
        m.after(fertilizer, enzymeExtract);
        m.after(Petrochemicals.acrylonitrile, biofuel);
    }
}
