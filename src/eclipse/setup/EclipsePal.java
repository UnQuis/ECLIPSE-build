package eclipse.setup;

import arc.graphics.*;

/**
 * The colours that mean the same thing across ECLIPSE's content, like vanilla's Pal. A colour used by one piece of
 * content stays with that content.
 */
public class EclipsePal{
    /** Heat glowing: furnace flames, heater glows, heat turrets and fire. (The interface's own heat orange is EclipseStyles.heat.) */
    public static final Color heatGlow = Color.valueOf("ff8a3d");
    /** Electricity: lightning, arcs, EMP and electrowinning. */
    public static final Color electric = Color.valueOf("8fd8ff");
    /** Jamming and interference: the Jammer, the Jammed status and EW pulses. */
    public static final Color jamming = Color.valueOf("b37aff");
}
