package eclipse.systems;

import arc.scene.ui.layout.*;
import arc.struct.*;
import eclipse.content.machines.gearpress.*;
import eclipse.qol.livemap.*;
import eclipse.test.*;
import mindustry.ui.fragments.*;
import org.junit.jupiter.api.*;

import static eclipse.content.materials.copper.Copper.*;
import static eclipse.test.TestGame.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * What ECLIPSE does when something goes wrong: the context it writes to the game log on a crash, and optional UI
 * extras that a game update broke staying off instead of crashing the game.
 */
class CrashLogTest{

    @BeforeAll
    static void boot(){
        TestGame.boot();
    }

    @Test
    void theCrashContextListsTheWorldsBuildingsAndRecentConfigures(){
        world(20, 20);
        place(GearPress.gearPress, 10, 10).configure(copperGear);
        String context = CrashLog.crashContext();
        assertTrue(context.contains("crash context") && context.contains("end of crash context"), () -> "header or footer missing:\n" + context);
        assertFalse(context.contains("could not read"), () -> "a section failed:\n" + context);
        assertTrue(context.contains("ECLIPSE buildings: ") && !context.contains("ECLIPSE buildings: none"), () -> "ECLIPSE buildings not listed:\n" + context);
        assertTrue(context.contains(": configured eclipse-"), () -> "the configure trail is missing:\n" + context);
    }

    @Test
    void anExtraThatFailsToInstallIsTurnedOffAndNoted(){
        boolean installed = assertDoesNotThrow(() -> CrashLog.optional("test extra", () -> { throw new NoSuchMethodError("renamed by a game update"); }));
        assertFalse(installed, "reported as installed");
        assertTrue(CrashLog.crashContext().contains("feature off: test extra"), "not noted in the crash context");
    }

    @Test
    void theVanillaInternalsTheUiExtrasReadStillExist(){
        //a game update that renames one of these turns its extra off; this names which
        Seq<String> missing = new Seq<>();
        for(String f : new String[]{"zoom", "panx", "pany"}){
            try{ LiveMap.mapField(f); }catch(Throwable t){ missing.add("MinimapFragment." + f + " (live map)"); }
        }
        field(missing, PlacementFragment.class, "blockPane", "block search");
        field(missing, PlacementFragment.class, "blockTable", "block search");
        field(missing, PlacementFragment.class, "menuHoverBlock", "block search");
        field(missing, PlacementFragment.class, "selectedBlocks", "block search");
        field(missing, MenuFragment.class, "customButtons", "menu");
        for(String f : new String[]{"maxWidth", "fillX", "expandX"}) field(missing, Cell.class, f, "small-screen fit");
        assertTrue(missing.isEmpty(), () -> "changed in this game version: " + missing);
    }

    static void field(Seq<String> missing, Class<?> type, String name, String user){
        try{
            type.getDeclaredField(name);
        }catch(NoSuchFieldException e){
            missing.add(type.getSimpleName() + "." + name + " (" + user + ")");
        }
    }
}
