package eclipse.qol.blocksearch;

import arc.*;
import eclipse.qol.common.*;
import mindustry.game.EventType.*;
import mindustry.mod.*;

/** Block Search as a mod of its own. ECLIPSE has it built in, so with ECLIPSE on it does nothing. */
public class BlockSearchMod extends Mod{

    public BlockSearchMod(){
        if(Standalone.eclipseRunning()) return;
        Events.on(ClientLoadEvent.class, e -> Standalone.install("Block Search", BlockSearch::install));
    }
}
