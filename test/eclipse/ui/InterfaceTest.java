package eclipse.ui;

import arc.*;
import arc.struct.*;
import eclipse.content.machines.blastfurnace.*;
import eclipse.content.machines.electricheater.*;
import eclipse.content.machines.gearpress.*;
import eclipse.content.machines.vacuumfreezer.*;
import eclipse.content.units.tankline.*;
import eclipse.test.*;
import mindustry.content.*;
import mindustry.gen.*;
import mindustry.ui.fragments.*;
import mindustry.world.*;
import org.junit.jupiter.api.*;

import static eclipse.test.TestGame.*;
import static org.junit.jupiter.api.Assertions.*;

/** The interface helpers whose logic can be checked without a screen: search, settings, the main menu and hints. */
class InterfaceTest{

    @BeforeAll
    static void boot(){
        TestGame.boot();
    }

    @Test
    void theBuildMenuSearchMatchesWordsInAnyOrderAcrossTabs(){
        assertTrue(BlockSearch.matches("press gear").contains(GearPress.gearPress), "'press gear' misses the Gear Press");
        assertTrue(BlockSearch.matches("FREEZER").contains(VacuumFreezer.vacuumFreezer), "'FREEZER' misses the Vacuum Freezer");
        assertTrue(BlockSearch.matches("  ").isEmpty(), "an empty search found blocks");
        Seq<Block> conveyors = BlockSearch.matches("conveyor");
        assertTrue(conveyors.contains(Blocks.conveyor) && conveyors.size >= 5, () -> "'conveyor' found " + conveyors);
    }

    @Test
    void everySettingIsNamedAndResetPutsTheDefaultsBack(){
        ObjectSet<String> keys = new ObjectSet<>();
        for(EclipseSettings.Setting s : EclipseSettings.all){
            assertTrue(keys.add(s.key), () -> "setting key used twice: " + s.key);
            assertTrue(Core.bundle.has("setting." + s.key + ".name") && Core.bundle.has("setting." + s.key + ".description"), () -> "no name or description for " + s.key);
            assertTrue(arc.util.Structs.contains(EclipseSettings.sections, s.section), () -> s.key + " is in an unknown section " + s.section);
        }
        Core.settings.put(EclipseSettings.terrainParticles.key, false);
        Core.settings.put(EclipseSettings.darkness.key, 30);
        assertFalse(EclipseSettings.terrainParticles.on(), "a switched-off setting reads as on");
        assertEquals(0.3f, EclipseSettings.darkness.fraction(), 0.001f, "a percent setting as a fraction");
        EclipseSettings.resetAll();
        assertTrue(EclipseSettings.terrainParticles.on(), "reset didn't switch it back on");
        assertEquals(1f, EclipseSettings.darkness.fraction(), "reset didn't restore the percent setting");
    }

    @Test
    void theMainMenuCountsWavesAndTime(){
        //an eclipse may come every 5th wave, as the HUD counts
        assertEquals(5, MenuSaves.nextEclipseWave(1));
        assertEquals(35, MenuSaves.nextEclipseWave(34));
        assertEquals(35, MenuSaves.nextEclipseWave(35));
        assertEquals(40, MenuSaves.nextEclipseWave(36));
        long now = 1_000_000_000_000L, min = 60_000L;
        assertEquals("just now", MenuSaves.ago(now, now - 10_000L));
        assertEquals("12 min ago", MenuSaves.ago(now, now - 12 * min));
        assertEquals("3 h ago", MenuSaves.ago(now, now - 180 * min));
        assertEquals("yesterday", MenuSaves.ago(now, now - 30 * 60 * min));
        assertEquals("5 days ago", MenuSaves.ago(now, now - 5 * 24 * 60 * min));
        assertEquals("2 h 10 min", MenuSaves.playtime(130 * min));
        assertEquals("45 min", MenuSaves.playtime(45 * min));
        //vanilla's "@database.button" has no subtitle of its own
        var database = new MenuFragment.MenuButton("@database.button", null, () -> {});
        assertEquals("database", EclipseMenu.key(database));
        assertNotNull(EclipseMenu.subtitle(database), "the Database button has no subtitle");
    }

    @Test
    void theHeatPreviewFindsTheMachineAHeaterFaces(){
        //a 2x2 heater left of, right of and below a 3x3 furnace, facing it
        world(30, 30);
        Building furnace = place(BlastFurnace.blastFurnace, 12, 11);
        Block heater = ElectricHeater.electricHeater;
        assertSame(furnace, PlacementHints.heatTarget(heater, 9, 11, 0), "from the left");
        assertSame(furnace, PlacementHints.heatTarget(heater, 14, 11, 2), "from the right");
        assertSame(furnace, PlacementHints.heatTarget(heater, 12, 8, 1), "from below");
    }

    @Test
    void theCodexDamageTableCountsAlternatingWeaponsOnce(){
        //Colossus: 780 every 110 ticks and 135 every 70 (its two mortars alternate: the game doubles each side's reload)
        assertEquals(780f * 60f / 110f + 135f * 60f / 70f, WikiTables.dps(TankLine.colossus), 1f, "Colossus damage per second");
    }
}
