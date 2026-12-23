package eclipse.content.planets;

import arc.*;
import arc.struct.*;
import eclipse.content.planets.hive.*;
import eclipse.content.planets.ironhold.*;
import eclipse.content.planets.tide.*;
import eclipse.content.turrets.bombard.*;
import eclipse.content.units.strikeline.*;
import eclipse.content.units.swarm.*;
import eclipse.content.units.tankline.*;
import eclipse.content.units.tide.*;
import eclipse.setup.*;
import eclipse.test.*;
import mindustry.content.*;
import mindustry.game.*;
import mindustry.game.EventType.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.storage.CoreBlock.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;

import java.util.stream.*;

import static eclipse.test.TestGame.*;
import static mindustry.Vars.*;
import static org.junit.jupiter.api.Assertions.*;

/** The faction planets: reachable from Serpulo, sharing its research and content, each generating its own terrain and faction. */
class PlanetsTest{

    static Stream<Planet> planets(){
        TestGame.boot();
        return Stream.of(TidePlanet.tide, HivePlanet.hive, IronholdPlanet.ironhold);
    }

    @ParameterizedTest
    @MethodSource("planets")
    void aPlanetCanBeReachedFromSerpuloAndBackAndSharesItsResearch(Planet planet){
        assertTrue(Planets.serpulo.launchCandidates.contains(planet), "Serpulo can't launch to it");
        assertTrue(planet.launchCandidates.contains(Planets.serpulo), "it can't launch back to Serpulo");
        assertTrue(planet.accessible && planet.allowLaunchToNumbered && planet.sectors.any(), "no sectors to land on");
        assertFalse(planet.sectors.get(planet.startSector).generateEnemyBase, "its start sector is an enemy base");
        assertSame(Planets.serpulo.techTree, planet.techTree, "research isn't shared with Serpulo");
        assertTrue(Blocks.duo.isOnPlanet(planet) && BombardDefinition.bombard.isOnPlanet(planet) && Items.copper.isOnPlanet(planet), "Serpulo and ECLIPSE content isn't shown there");
    }

    static ObjectSet<UnitType> faction(Planet planet){
        if(planet == TidePlanet.tide) return ObjectSet.with(Tide.skiff, Tide.slicker, Tide.frostwake, Tide.lamprey, Tide.cinderwake, Tide.maelstrom, Tide.lurker, Tide.barracuda, Tide.abyss);
        if(planet == HivePlanet.hive) return ObjectSet.with(Swarm.mite, Swarm.wasp, Swarm.spitter, Swarm.brood, Swarm.behemoth, Swarm.scrabba);
        return ObjectSet.with(TankLine.reaper, TankLine.bulwark, TankLine.rampart, TankLine.annihilator, TankLine.colossus,
            StrikeLine.wraith, StrikeLine.interceptor, StrikeLine.valkyrie, StrikeLine.tempest, StrikeLine.leviathan);
    }

    @ParameterizedTest
    @MethodSource("planets")
    void itsSectorsShowItsTerrainAndOnlyItsFactionAttacks(Planet planet){
        ObjectSet<UnitType> own = faction(planet);
        String tag = planet == TidePlanet.tide ? "tide-world" : planet == HivePlanet.hive ? "swarm-world" : "dominion-world";
        //the floors this planet's generator swaps in: its own terrain
        ObjectSet<Block> theme = new ObjectSet<>();
        for(Block b : ((FactionPlanetGenerator)planet.generator).swap.values()) if(b instanceof mindustry.world.blocks.environment.Floor) theme.add(b);
        //the start sector and an ordinary one (generating a sector takes a couple of seconds)
        for(int id : new int[]{planet.startSector, 40}){
            world(10, 10);
            world.loadSector(planet.sectors.get(id));
            int liquid = 0, themed = 0, serpulo = 0, seaSpawns = 0, deepSpawns = 0;
            boolean core = false;
            for(Tile tile : world.tiles){
                if(tile.floor().isLiquid) liquid++;
                if(theme.contains(tile.floor())) themed++;
                //no Serpulo terrain left: not its special floors (tar, hot rock) or enemy-base floors either
                for(Block b : new Block[]{tile.floor(), tile.build == null ? tile.block() : Blocks.air}) if(b.minfo.mod == null && b != Blocks.air) serpulo++;
                if(tile.overlay() == Blocks.spawn){
                    if(tile.floor().isDeep()) deepSpawns++;
                    if(tile.floor().isLiquid) seaSpawns++;
                }
                core |= tile.build instanceof CoreBuild && tile.team() == state.rules.defaultTeam;
            }
            String where = planet.name + " sector " + id;
            float size = world.width() * world.height();
            assertTrue(core, () -> where + " has no player core");
            assertTrue(themed / size >= 0.1f, () -> where + " barely shows its terrain");
            assertEquals(0, serpulo, () -> where + ": tiles of Serpulo terrain left");
            if(planet == TidePlanet.tide){
                assertTrue(liquid / size >= 0.3f, () -> where + " is less than 30% water");
                assertTrue(seaSpawns > 0, () -> where + " has no spawn at sea for submarines");
            }else{
                assertEquals(0, deepSpawns, () -> where + " has a spawn in deep water, where its faction's ground units would drown");
            }
            if(!state.rules.waves) continue;
            assertEquals(tag, state.rules.tags.get(FactionWaves.tag), () -> where + " didn't get its faction's waves");
            assertFalse(state.rules.spawns.contains(g -> !own.contains(g.type)), () -> where + " sends another faction's units");
            //an invasion writes fresh vanilla waves into a captured sector: the next load gives it back to the faction
            state.rules.spawns.add(new SpawnGroup(UnitTypes.dagger));
            Events.fire(new WorldLoadEndEvent());
            assertFalse(state.rules.spawns.contains(g -> !own.contains(g.type)), () -> where + " kept vanilla waves added later (an invasion)");
        }
    }
}
