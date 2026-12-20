package eclipse.qol.lineupgrader;

import eclipse.qol.common.*;
import mindustry.mod.*;

/** Line Upgrader (ECLIPSE's Upgrade Section) as a mod of its own. ECLIPSE has it built in, so with ECLIPSE on it does nothing. */
public class LineUpgraderMod extends Mod{

    public LineUpgraderMod(){
        if(Standalone.eclipseRunning()) return;
        //registered here, early, so the Controls menu lists the key
        UpgradePlanner.init("line-upgrader");
    }
}
