package eclipse.qol.common;

import arc.util.*;
import mindustry.mod.Mods.*;

import static mindustry.Vars.*;

/** For a QOL feature of ECLIPSE that is also published as a mod of its own (qol/README.md in ECLIPSE). */
public class Standalone{

    /**
     * Whether ECLIPSE, which has the feature built in, is installed and on: the mod of its own then does nothing. ECLIPSE is
     * a soft dependency of every QOL mod, so it has loaded before this is asked.
     */
    public static boolean eclipseRunning(){
        LoadedMod mod = mods.getMod("eclipse");
        return mod != null && mod.enabled();
    }

    /** Installs a hook into the game's interface; one a game update broke is turned off and logged, never thrown on. */
    public static void install(String name, Runnable install){
        try{
            install.run();
        }catch(Throwable t){
            Log.err("[" + name + "] doesn't fit this game version and is turned off", t);
        }
    }
}
