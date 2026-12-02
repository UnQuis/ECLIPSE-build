package eclipse.defs;

import arc.struct.*;

/**
 * A line of units defined in one file (see {@link ContentFamily}): every unit's definition and texts, how it is built
 * (factory plans, reconstructor upgrades) and its research. Lives in its own folder under src/eclipse/content/units/ with the
 * units' sprites. Unit lines load before every block, so a block may build their units. See docs/units-and-factions.md.
 */
public abstract class UnitLine extends ContentFamily{
    /** How to beat each enemy unit, by name (without "eclipse-"), set with {@link #counter}. */
    public final ObjectMap<String, String> counters = new ObjectMap<>();

    /** Gives the unit called {@code unit} ("reaper") its name, description and wiki page. Call in the constructor. */
    protected void unit(String unit, String name, String description, String wiki){
        text(unit, name, description, wiki);
    }

    /** How to beat the enemy unit called {@code unit}, shown as a tip on its wiki page. Call in the constructor. */
    protected void counter(String unit, String text){
        counters.put(unit, text);
    }
}
