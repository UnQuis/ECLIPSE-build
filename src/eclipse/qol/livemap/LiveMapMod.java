package eclipse.qol.livemap;

import arc.*;
import eclipse.qol.common.*;
import mindustry.game.EventType.*;
import mindustry.mod.*;

/** Live Map as a mod of its own. ECLIPSE has it built in, so with ECLIPSE on it does nothing. */
public class LiveMapMod extends Mod{

    public LiveMapMod(){
        if(Standalone.eclipseRunning()) return;
        Events.on(ClientLoadEvent.class, e -> Standalone.install("Live Map", LiveMap::install));
    }
}
