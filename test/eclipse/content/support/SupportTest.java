package eclipse.content.support;

import arc.struct.*;
import eclipse.content.support.WaveDisruptionArray.*;
import eclipse.content.support.emergencyrepairdispatchbay.*;
import eclipse.content.support.emergencyrepairdispatchbay.RepairDispatchBay.*;
import eclipse.content.support.temporalinterferencearray.*;
import eclipse.content.support.unitshieldbeacon.*;
import eclipse.content.support.unitshieldbeacon.UnitShieldBeacon.*;
import eclipse.content.support.wavedisruptionarray.*;
import eclipse.content.support.waveintelligencescanner.*;
import eclipse.systems.*;
import eclipse.test.*;
import mindustry.content.*;
import mindustry.game.*;
import mindustry.gen.*;
import org.junit.jupiter.api.*;

import static eclipse.content.materials.ironoxide.IronOxide.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static eclipse.test.TestGame.*;
import static mindustry.Vars.*;
import static org.junit.jupiter.api.Assertions.*;

/** Strategic support blocks: wave intelligence, wave delays, unit shields and remote repair. */
class SupportTest{

    @BeforeAll
    static void boot(){
        TestGame.boot();
    }

    /** Timed waves with a long countdown (nothing spawns during a test) from one ground spawn point; wave 5 next. */
    static SpawnGroup[] waves(){
        state.rules.waves = true;
        state.rules.waveTimer = true;
        state.rules.waveSpacing = 60f * 600f;
        state.wavetime = 60f * 300f;
        state.wave = 5;
        world.tile(50, 30).setOverlay(Blocks.spawn);
        spawner.reset();
        SpawnGroup daggers = new SpawnGroup(UnitTypes.dagger){{ begin = 0; unitScaling = 2f; unitAmount = 2; }};
        SpawnGroup boss = new SpawnGroup(UnitTypes.fortress){{ begin = 4; end = 4; effect = StatusEffects.boss; shields = 30f; }};
        state.rules.spawns = Seq.with(daggers, boss);
        return new SpawnGroup[]{daggers, boss};
    }

    @Test
    void theWaveScannerReportsWhatTheGameWillSpawn(){
        world(60, 60);
        SpawnGroup[] groups = waves();
        int daggers = groups[0].getSpawned(state.wave - 1) * spawner.countGroundSpawns(), bosses = groups[1].getSpawned(state.wave - 1) * spawner.countGroundSpawns();
        Seq<WaveInfo.Entry> report = WaveInfo.nextWave();
        WaveInfo.Entry d = report.find(e -> e.type == UnitTypes.dagger), f = report.find(e -> e.type == UnitTypes.fortress);
        assertEquals(daggers, d == null ? 0 : d.count, "daggers");
        assertTrue(f != null && f.count == bosses && f.boss, "the boss group");
        assertTrue(f.shields >= 30f, "the boss's shields");

        place(WaveIntelligenceScanner.waveScanner, 10, 10);
        place(Blocks.powerSource, 9, 10);
        Seq<String> lines = WaveScanner.reportLines();
        assertTrue(lines.contains(l -> l.startsWith(daggers + " " + UnitTypes.dagger.localizedName + " (")), () -> "no dagger line: " + lines);
        assertTrue(lines.contains(l -> l.contains(UnitTypes.fortress.localizedName)), () -> "no boss line: " + lines);
    }

    @Test
    void disruptionArraysDelayTheWaveOnceThenLockForTwoWaves(){
        world(60, 60);
        waves();
        DisruptionBuild first = (DisruptionBuild)place(WaveDisruptionArrayDefinition.waveDisruptionArray, 10, 10);
        DisruptionBuild second = (DisruptionBuild)place(WaveDisruptionArrayDefinition.waveDisruptionArray, 14, 10);
        place(Blocks.powerSource, 8, 10);
        place(Blocks.powerSource, 16, 10);
        step(60);
        float delay = ((WaveDisruptionArray)WaveDisruptionArrayDefinition.waveDisruptionArray).delay;
        first.charge = second.charge = 1f;
        assertEquals(delay, delayFrom(first), 0.01f, "the first activation's delay");
        assertEquals(0f, delayFrom(second), "a second array added a delay during the shared lockout");
        state.wave += 2;
        assertEquals(delay, delayFrom(second), 0.01f, "the array didn't unlock two waves later");
    }

    @Test
    void theTemporalArrayAddsItsLongDelayAndSharesTheLockout(){
        world(60, 60);
        waves();
        DisruptionBuild temporal = (DisruptionBuild)place(TemporalInterferenceArray.temporalArray, 20, 20);
        place(Blocks.powerSource, 18, 20); //touches the 4x4 array
        DisruptionBuild array = (DisruptionBuild)place(WaveDisruptionArrayDefinition.waveDisruptionArray, 10, 10);
        place(Blocks.powerSource, 8, 10);
        step(60);
        temporal.charge = array.charge = 1f;
        assertEquals(((WaveDisruptionArray)TemporalInterferenceArray.temporalArray).delay, delayFrom(temporal), 0.01f, "the temporal array's delay");
        assertEquals(0f, delayFrom(array), "a disruption array stacked its delay on the temporal one");
    }

    /** How much later the next wave comes after switching the array on. */
    static float delayFrom(DisruptionBuild array){
        float before = state.wavetime;
        array.configure(true);
        return state.wavetime - before;
    }

    /** A friendly or enemy mono that stays where it is put. */
    static Unit idle(Team team, int x, int y){
        Unit u = UnitTypes.mono.create(team);
        u.set(x * 8f, y * 8f);
        u.apply(StatusEffects.unmoving, 1e9f);
        u.add();
        return u;
    }

    @Test
    void theShieldBeaconShieldsFriendlyUnitsInRangeUpToItsCap(){
        world(100, 60);
        place(Blocks.coreShard, 5, 5); //the game only finds a team's units while the team has a core
        BeaconBuild beacon = (BeaconBuild)place(UnitShieldBeaconDefinition.unitShieldBeacon, 30, 30);
        place(Blocks.powerSource, 28, 30);
        UnitShieldBeacon type = (UnitShieldBeacon)beacon.block;
        beacon.pool = type.poolCapacity;
        Unit near = idle(Team.sharded, 34, 30), leaver = idle(Team.sharded, 26, 30), ownShield = idle(Team.sharded, 30, 34),
            far = idle(Team.sharded, 70, 30), enemy = idle(Team.crux, 30, 26);
        ownShield.shield = 200f;
        step(60 * 2);
        assertTrue(beacon.pool <= type.poolCapacity - type.unitCap * 2f + 15f, () -> "the pool wasn't charged for the shields it granted: pool " + beacon.pool
            + " of " + type.poolCapacity + ", cap " + type.unitCap + ", shields " + near.shield + " / " + leaver.shield);
        step(60 * 3);
        assertTrue(near.shield > 0f, "a friendly unit in range got no shield");
        assertTrue(near.shield <= type.unitCap + 0.01f, "a shield above the cap");
        assertTrue(leaver.shield > 0f, "the unit about to leave had no shield inside the field");
        leaver.set(90 * 8f, 30 * 8f);
        step(60);
        assertEquals(0f, leaver.shield, 0.01f, "the shield stayed after leaving the field");
        assertEquals(200f, ownShield.shield, 0.01f, "a unit's own shield was changed");
        assertEquals(0f, far.shield, "a unit out of range got a shield");
        assertEquals(0f, enemy.shield, "an enemy got a shield");
    }

    @Test
    void theRepairBayRepairsOnlyItsTargetAndSpendsExactlyWhatItNeeds(){
        world(60, 60);
        BayBuild bay = (BayBuild)place(EmergencyRepairDispatchBay.repairDispatchBay, 20, 20);
        place(Blocks.powerSource, 18, 20);
        Building wall = place(Blocks.titaniumWall, 25, 20), other = place(Blocks.titaniumWall, 25, 22);
        wall.health = wall.maxHealth * 0.3f;
        other.health = other.maxHealth * 0.3f;
        bay.items.add(titaniumRod, 10);
        bay.configure(wall.pos());
        int rods = (int)Math.ceil(wall.maxHealth * 0.7f / ((RepairDispatchBay)bay.block).healthPerStock);
        step(60 * 24);
        assertEquals(wall.maxHealth, wall.health, 0.01f, "the target's health");
        assertEquals(other.maxHealth * 0.3f, other.health, 0.01f, "a building it wasn't aimed at was repaired");
        assertEquals(rods, 10 - bay.items.get(titaniumRod), "titanium rods used");
    }

    @Test
    void theRepairBayUsesThermiteFirstForTwiceTheRepair(){
        RepairDispatchBay type = (RepairDispatchBay)EmergencyRepairDispatchBay.repairDispatchBay;
        assertSame(thermite, type.strongStock, "the bay's stronger stock");
        assertTrue(type.healthPerStrongStock >= type.healthPerStock * 2f, "thermite repairs less than twice a rod");
        world(30, 30);
        BayBuild bay = (BayBuild)place(type, 10, 10);
        place(Blocks.powerSource, 12, 10);
        Building wall = place(Blocks.thoriumWallLarge, 15, 10);
        wall.health = 1f;
        bay.items.add(thermite, 1);
        bay.items.add(titaniumRod, 1);
        bay.configure(wall.pos());
        step(60); //one second at 150 health/s: less than one thermite's 240, so the rod must still be there
        assertFalse(bay.items.has(thermite), "thermite wasn't used first");
        assertTrue(bay.items.has(titaniumRod), "the rod was used while thermite repair was left");
    }
}
