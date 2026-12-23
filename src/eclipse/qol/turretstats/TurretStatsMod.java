package eclipse.qol.turretstats;

import eclipse.qol.common.*;
import mindustry.mod.*;

/** Turret Stats as a mod of its own. ECLIPSE has it built in, so with ECLIPSE on it does nothing. */
public class TurretStatsMod extends Mod{

    public TurretStatsMod(){
        if(Standalone.eclipseRunning()) return;
        TurretStats.init();
    }
}
