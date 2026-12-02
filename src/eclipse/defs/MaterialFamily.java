package eclipse.defs;

import arc.struct.*;
import eclipse.world.EclipseSerpuloGenerator.*;
import mindustry.world.*;

/**
 * A family of materials defined in one file (see {@link ContentFamily}): its items and liquids, its ore and where that
 * ore forms, their texts and wiki pages, research and place in the menus. Lives in its own folder under
 * src/eclipse/content/materials/ with their sprites (an ore's sprites in an environment/ subfolder). Material families load
 * before any other ECLIPSE content. See docs/adding-content.md.
 */
public abstract class MaterialFamily extends ContentFamily{
    /** The veins this family's ores form on generated Serpulo maps, set with {@link #vein}. */
    public final Seq<OreVein> veins = new Seq<>();

    /**
     * Makes an ore form veins on generated Serpulo maps (and on premade maps in custom games): noise scale (bigger, larger
     * veins), threshold near the core and at the far edge (higher, rarer) and minimum distance from the core (0-1 of the map).
     * Call in {@link #create()}, after making the ore.
     */
    protected void vein(Block ore, float scale, float near, float far, float minDst){
        veins.add(new OreVein(ore, scale, near, far, minDst));
    }
}
