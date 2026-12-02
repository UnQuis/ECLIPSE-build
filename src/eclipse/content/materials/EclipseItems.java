package eclipse.content.materials;

import eclipse.content.planets.hive.*;
import eclipse.content.planets.ironhold.*;
import eclipse.content.planets.tide.*;
import mindustry.content.*;
import mindustry.io.*;
import mindustry.type.*;

/**
 * ECLIPSE's own items are defined in their material folders (src/eclipse/content/materials/). This holds the two vanilla items
 * ECLIPSE uses as its own: tungsten and carbide.
 */
public class EclipseItems{
    public static Item tungsten, tungstenCarbide;

    /**
     * ECLIPSE's tungsten and tungsten carbide are vanilla's tungsten and carbide (see load()).
     * Saves from before name the old items "eclipse-tungsten" and "eclipse-tungsten-carbide": the game's own fallback map
     * reads them as the vanilla items, so nothing in a core, a machine or on a belt is lost. Vanilla shows the two items on
     * Erekir only (its research tree); ECLIPSE uses them on Serpulo and its own planets too.
     */
    public static void mergeIntoVanilla(){
        SaveFileReader.fallback.put("eclipse-tungsten", "tungsten");
        SaveFileReader.fallback.put("eclipse-tungsten-carbide", "carbide");
        for(Item i : new Item[]{Items.tungsten, Items.carbide}){
            i.shownPlanets.add(Planets.serpulo);
            i.shownPlanets.add(TidePlanet.tide);
            i.shownPlanets.add(HivePlanet.hive);
            i.shownPlanets.add(IronholdPlanet.ironhold);
        }
    }

    /** ECLIPSE uses vanilla tungsten and carbide, one of each in the game (old saves' items load as them: mergeIntoVanilla). */
    public static void load(){
        tungsten = Items.tungsten;
        tungstenCarbide = Items.carbide;
    }
}
