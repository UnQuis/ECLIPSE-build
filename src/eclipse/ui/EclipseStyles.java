package eclipse.ui;

import arc.graphics.*;
import eclipse.qol.common.*;

/**
 * ECLIPSE's interface look in one place: the shared colours, frames and button styles ({@link QolStyles}) and ECLIPSE's
 * own. UI code imports this statically ({@code import static eclipse.ui.EclipseStyles.*}) and takes its colours from
 * here instead of writing Color.valueOf values.
 */
public class EclipseStyles extends QolStyles{
    //the eclipse itself: menu backdrop, loading screen, landing
    public static final Color
        eclipseDisk = Color.valueOf("07080a"),
        eclipseShade = Color.valueOf("060709"),
        eclipseAmber = Color.valueOf("f59e0b"),
        eclipseCyan = Color.valueOf("38bdf8"),
        eclipseFlare = Color.valueOf("ff8a3d"),
        menuGrid = Color.valueOf("2a2e393d"),
        crater = Color.valueOf("0c0e12"),
        craterLight = Color.valueOf("12151b"),
        sunLight = Color.valueOf("fff4d8"),
        sunEdge = Color.valueOf("ffd890");

    //what the main menu calls them
    public static final Color
        continueLit = glassLit,
        continueFrame = accentFrame,
        planetFill = deepGlass;

    /** Recipe tiers 0 to 5. */
    static final Color[] tiers = {silver, silver, good, cyan, violet, coral};

    public static Color tierColor(int tier){
        return tiers[Math.max(0, Math.min(tier, 5))];
    }
}
