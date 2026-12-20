package eclipse.setup;

import arc.*;
import arc.struct.*;
import eclipse.content.units.strikeline.*;
import eclipse.content.units.swarm.*;
import eclipse.content.units.tankline.*;
import eclipse.content.units.tide.*;
import eclipse.test.*;
import mindustry.content.*;
import mindustry.game.*;
import mindustry.game.EventType.*;
import mindustry.type.*;
import mindustry.world.blocks.environment.*;
import org.junit.jupiter.api.*;

import static eclipse.test.TestGame.*;
import static mindustry.Vars.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * The factions join the waves of every custom game and campaign sector in their own rhythms: the Swarm every 2nd wave,
 * the Dominion every 3rd, the Tide every 5th.
 */
class FactionWavesTest{

    @BeforeAll
    static void boot(){
        TestGame.boot();
    }

    static ObjectSet<UnitType> swarm(){
        return ObjectSet.with(Swarm.mite, Swarm.wasp, Swarm.spitter, Swarm.brood, Swarm.behemoth, Swarm.scrabba);
    }

    static ObjectSet<UnitType> dominion(){
        return ObjectSet.with(TankLine.reaper, TankLine.bulwark, TankLine.rampart, TankLine.annihilator, TankLine.colossus,
            StrikeLine.wraith, StrikeLine.interceptor, StrikeLine.valkyrie, StrikeLine.tempest, StrikeLine.leviathan);
    }

    static ObjectSet<UnitType> tide(){
        return ObjectSet.with(Tide.skiff, Tide.slicker, Tide.frostwake, Tide.lamprey, Tide.cinderwake, Tide.maelstrom);
    }

    @Test
    void eachFactionSendsOnlyItsOwnUnitsAndHasABoss(){
        Object[][] factions = {{"Swarm", FactionWaves.swarmWaves(), swarm()}, {"Dominion", FactionWaves.dominionWaves(), dominion()}, {"Tide", FactionWaves.tideWaves(), tide()}};
        for(Object[] f : factions){
            @SuppressWarnings("unchecked") Seq<SpawnGroup> waves = (Seq<SpawnGroup>)f[1];
            @SuppressWarnings("unchecked") ObjectSet<UnitType> own = (ObjectSet<UnitType>)f[2];
            assertFalse(waves.contains(g -> !own.contains(g.type)), () -> f[0] + " sends a unit that isn't its own");
            assertTrue(waves.contains(g -> g.effect == StatusEffects.boss), () -> f[0] + " has no boss");
        }
    }

    @Test
    void eachFactionComesOnlyOnItsOwnWaves(){
        Seq<SpawnGroup> swarm = FactionWaves.swarmWaves(), dominion = FactionWaves.dominionWaves(), tide = FactionWaves.tideWaves();
        int firstJoint = -1;
        for(int i = 0; i < 150; i++){
            int wave = i, number = i + 1;
            boolean s = swarm.contains(g -> g.getSpawned(wave) > 0), d = dominion.contains(g -> g.getSpawned(wave) > 0), t = tide.contains(g -> g.getSpawned(wave) > 0);
            assertFalse(s && (i - FactionWaves.swarmPhase) % FactionWaves.swarmSpacing != 0, () -> "the Swarm came off its rhythm on wave " + number);
            assertFalse(d && (i - FactionWaves.dominionPhase) % FactionWaves.dominionSpacing != 0, () -> "the Dominion came off its rhythm on wave " + number);
            assertFalse(t && (i - FactionWaves.tidePhase) % FactionWaves.tideSpacing != 0, () -> "the Tide came off its rhythm on wave " + number);
            if(s && d && firstJoint < 0) firstJoint = number;
        }
        assertTrue(swarm.contains(g -> g.getSpawned(1) > 0), "the Swarm should first come on wave 2");
        assertTrue(dominion.contains(g -> g.getSpawned(2) > 0), "the Dominion should first come on wave 3");
        assertEquals(6, firstJoint, "the first wave the Swarm and the Dominion arrive together");
    }

    @Test
    void theFactionsJoinACustomGameOnceAndLeaveTheMapsOwnWavesAlone(){
        world(30, 30);
        Seq<SpawnGroup> mapWaves = Seq.with(new SpawnGroup(UnitTypes.dagger));
        state.rules.waves = true;
        state.rules.spawns = mapWaves;
        Events.fire(new PlayEvent());
        int size = state.rules.spawns.size;
        assertEquals(1, mapWaves.size, "the map's own wave list was changed");
        assertTrue(state.rules.spawns.contains(g -> g.type == UnitTypes.dagger), "the map's waves are gone");
        assertTrue(state.rules.spawns.contains(g -> swarm().contains(g.type)) && state.rules.spawns.contains(g -> dominion().contains(g.type))
            && state.rules.spawns.contains(g -> tide().contains(g.type)), "not every faction joined");
        Events.fire(new PlayEvent());
        assertEquals(size, state.rules.spawns.size, "the factions were added twice");
    }

    @Test
    void anOlderSaveGetsTheFactionsAndLaterUnitsOnLoadOnce(){
        world(30, 30);
        //a save from before the factions
        state.rules.waves = true;
        state.rules.spawns = Seq.with(new SpawnGroup(UnitTypes.dagger));
        Events.fire(new WorldLoadEndEvent());
        assertTrue(state.rules.spawns.contains(g -> swarm().contains(g.type)), "a save from before the factions didn't get them");

        //a save with only the Swarm and the Dominion: the Tide joins, once
        state.rules.spawns = Seq.with(new SpawnGroup(UnitTypes.dagger));
        state.rules.tags.put(FactionWaves.tag, "swarm+dominion");
        Events.fire(new WorldLoadEndEvent());
        int size = state.rules.spawns.size;
        Events.fire(new WorldLoadEndEvent());
        assertTrue(state.rules.spawns.contains(g -> g.type == Tide.skiff), "the Tide didn't join");
        assertFalse(state.rules.spawns.contains(g -> g.type == Swarm.mite), "the other factions were added again");
        assertEquals(size, state.rules.spawns.size, "added twice");

        //a save from before Scrabba and the Lamprey: they join their factions' rhythms
        state.rules.spawns = Seq.with(new SpawnGroup(UnitTypes.dagger));
        state.rules.tags.put(FactionWaves.tag, "swarm+dominion+tide");
        Events.fire(new WorldLoadEndEvent());
        assertTrue(state.rules.spawns.contains(g -> g.type == Swarm.scrabba) && state.rules.spawns.contains(g -> g.type == Tide.lamprey), "Scrabba or the Lamprey didn't join");
        assertFalse(state.rules.spawns.contains(g -> g.type == Swarm.mite), "the other units were added again");
    }

    @Test
    void inPvpTheFactionsOnlyJoinWavesThatBelongToNobody(){
        world(60, 60);
        place(Blocks.coreShard, 10, 10);
        place(Blocks.coreShard, 50, 50, 0, Team.blue);
        for(Team waveTeam : new Team[]{Team.crux, Team.blue}){
            state.rules = new Rules();
            state.rules.pvp = true;
            state.rules.waves = true;
            state.rules.waveTeam = waveTeam;
            FactionWaves.apply();
            boolean joined = state.rules.spawns.contains(g -> swarm().contains(g.type));
            //crux owns no core here, so its waves attack every team alike; blue is a player's team
            assertEquals(waveTeam == Team.crux, joined, () -> "factions joined: " + joined + ", with the waves belonging to " + waveTeam.name);
        }
    }

    @Test
    void onErekirFactionUnitsGetShieldsWorthTwiceTheirHealth(){
        world(10, 10);
        state.rules.planet = Planets.serpulo;
        float serpulo = FactionWaves.local(FactionWaves.dominionWaves()).find(g -> g.type == TankLine.reaper).shields;
        state.rules.planet = Planets.erekir;
        float erekir = FactionWaves.local(FactionWaves.dominionWaves()).find(g -> g.type == TankLine.reaper).shields;
        assertEquals(0f, serpulo, "shields on Serpulo");
        assertEquals(TankLine.reaper.health * (FactionWaves.erekirToughness - 1f), erekir, 0.5f, "a Reaper's shields on Erekir");
    }

    @Test
    void groundUnitsFromEverySpawnAreKeptOffASpawnOnDeepWater(){
        //a map with one spawn on deep water and one on land: walking faction units come from the land spawn only
        world(60, 60);
        for(int x = 0; x < 20; x++) for(int y = 0; y < 60; y++) world.tile(x, y).setFloor((Floor)Blocks.deepwater);
        world.tile(10, 30).setOverlay(Blocks.spawn);
        world.tile(50, 30).setOverlay(Blocks.spawn);
        spawner.reset();
        state.rules.waves = true;
        state.rules.spawns = new Seq<>();
        FactionWaves.apply();
        int land = world.tile(50, 30).pos();
        Seq<SpawnGroup> walkers = state.rules.spawns.select(g -> !g.type.flying && !g.type.hovering && !g.type.naval && g.type.canDrown && g.type.name.startsWith("eclipse-"));
        assertTrue(walkers.any(), "no walking faction units to check");
        assertTrue(walkers.allMatch(g -> g.spawn == land), "a walking faction unit can come from the spawn on deep water");
    }
}
