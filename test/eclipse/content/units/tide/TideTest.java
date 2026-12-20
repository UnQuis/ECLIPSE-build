package eclipse.content.units.tide;

import arc.math.geom.*;
import arc.struct.*;
import eclipse.content.turrets.sonar.*;
import eclipse.content.turrets.*;
import eclipse.setup.*;
import eclipse.test.*;
import mindustry.ai.*;
import mindustry.content.*;
import mindustry.entities.units.*;
import mindustry.game.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.world.blocks.environment.*;
import org.junit.jupiter.api.*;

import static eclipse.test.TestGame.*;
import static mindustry.Vars.*;
import static org.junit.jupiter.api.Assertions.*;

/** The Tide: amphibious boats, the Lamprey, and submarines that hide under water. */
class TideTest{

    @BeforeAll
    static void boot(){
        TestGame.boot();
    }

    /** A world whose west part (x below waterEdge) is deep water. */
    static void coast(int width, int height, int waterEdge){
        world(width, height);
        for(int x = 0; x < waterEdge; x++) for(int y = 0; y < height; y++) world.tile(x, y).setFloor((Floor)Blocks.deepwater);
    }

    static Unit spawn(UnitType type, float x, float y){
        Unit u = type.create(Team.crux);
        u.set(x * 8f, y * 8f);
        u.add();
        return u;
    }

    @Test
    void boatsCrossDeepWaterAndAreSlowOnLand(){
        coast(200, 140, 100);
        Unit wet = spawn(Tide.skiff, 30, 70), dry = spawn(Tide.skiff, 150, 70);
        float wetStart = wet.x, dryStart = dry.x, health = wet.health;
        for(int i = 0; i < 120; i++){
            wet.moveAt(new Vec2(wet.speed(), 0f));
            dry.moveAt(new Vec2(dry.speed(), 0f));
            step(1);
        }
        assertFalse(wet.dead || wet.health < health, "the boat drowned or took damage in deep water");
        assertFalse(wet.hasEffect(StatusEffects.slow), "slowed on water");
        assertTrue(dry.hasEffect(StatusEffects.slow), "not slowed on land");
        float onWater = wet.x - wetStart, onLand = dry.x - dryStart;
        assertTrue(onLand < onWater * 0.6f, () -> "2 s on land went " + onLand / 8f + " blocks against " + onWater / 8f + " on water");
        assertEquals(Pathfinder.costHover, Tide.skiff.flowfieldPathType, "waves path it like a hover unit, over water and land");
    }

    @Test
    void boatsDriveOverPlayerWallsButStopAtTerrainWalls(){
        //regression (1.2.3): boats used an entity without tile collision and ended up inside rock walls
        world(60, 40);
        for(int y = 0; y < 40; y++){
            for(int x = 15; x < 18; x++) place(Blocks.copperWall, x, y);
            for(int x = 40; x < 43; x++) world.tile(x, y).setBlock(Blocks.stoneWall);
        }
        Unit boat = spawn(Tide.slicker, 8, 20);
        assertInstanceOf(TideBoatUnit.class, boat, "the boat's entity");
        for(int i = 0; i < 600 && !boat.dead; i++){
            boat.vel.set(1.5f, 0f);
            step(1);
        }
        assertFalse(boat.dead, "the boat died");
        assertTrue(boat.tileX() >= 18, () -> "a player wall stopped it at tile " + boat.tileX());
        assertTrue(boat.tileX() < 40, () -> "it drove into the rock wall, to tile " + boat.tileX());
    }

    @Test
    void theBoatEntityIsKnownToSavesAndClients(){
        world(10, 10);
        Unit boat = spawn(Tide.skiff, 5, 5);
        //saves look entities up by name, clients by id
        assertInstanceOf(TideBoatUnit.class, EntityMapping.map("eclipse-tide-boat").get(), "by name");
        assertInstanceOf(TideBoatUnit.class, EntityMapping.map(boat.classId()).get(), "by id");
    }

    @Test
    void aLampreyLeapsOverAWallOntoATurretAndFreezesItUntilKilled(){
        world(60, 60);
        for(int x = 0; x < 60; x++) for(int y = 0; y < 20; y++) world.tile(x, y).setFloor((Floor)Blocks.deepwater);
        for(int x = 24; x <= 36; x++) place(Blocks.titaniumWall, x, 22); //between the shore and the turret
        Building duo = place(Blocks.duo, 30, 26);
        Unit lamprey = spawn(Tide.lamprey, 30, 17);
        boolean flew = false;
        for(int i = 0; i < 60 * 3; i++){
            step(1);
            flew |= lamprey.isFlying();
        }
        assertTrue(flew, "it never left the ground");
        assertTrue(lamprey.hasEffect(Tide.latched), () -> "it did not clamp on, " + lamprey.dst(duo) / 8f + " tiles from the turret");
        assertTrue(duo.timeScale() < 0.01f, "the turret was not frozen");
        assertTrue(duo.health < duo.maxHealth, "the turret was not drained");
        lamprey.kill();
        step(60);
        assertTrue(duo.timeScale() > 0.99f, "the turret stayed frozen after the Lamprey died");
    }

    @Test
    void aLampreyNeverClampsOntoAWall(){
        world(40, 40);
        place(Blocks.copperWall, 20, 22);
        Unit lamprey = spawn(Tide.lamprey, 20, 20.8f);
        step(30);
        assertFalse(lamprey.hasEffect(Tide.latched), "it clamped onto a wall");
    }

    /** An enemy submarine that never acts on its own and can't die. */
    static Unit idleSub(UnitType type, int x, int y){
        Unit u = type.create(Team.crux);
        u.set(x * 8f, y * 8f);
        u.controller(new UnitController(){
            Unit unit;
            @Override public void unit(Unit unit){ this.unit = unit; }
            @Override public Unit unit(){ return unit; }
        });
        u.maxHealth = u.health = 1e6f;
        u.add();
        return u;
    }

    @Test
    void aSubmergedSubmarineCanOnlyBeHitOnceASonarFindsIt(){
        coast(200, 140, 100);
        Unit sub = idleSub(Tide.lurker, 40, 20);
        place(Blocks.duo, 34, 20);
        itemSource(33, 20, Items.graphite);
        step(180);
        assertTrue(sub.hasEffect(Tide.submerged), "the sub did not dive");
        assertFalse(sub.targetable(Team.sharded) || sub.hittable(), "a submerged sub can be targeted or hit");
        assertEquals(sub.maxHealth, sub.health, "a Duo hit the submerged sub");

        place(Sonar.sonar, 34, 24);
        place(Blocks.powerSource, 33, 24);
        boolean contact = false;
        for(int i = 0; i < 300; i++){
            step(1);
            contact |= sub.hasEffect(Tide.sonarContact);
        }
        assertTrue(contact, "the Sonar never found the sub");
        assertTrue(sub.health < sub.maxHealth, "the Duo didn't hit the sub on sonar contact");
    }

    @Test
    void minesReachSubmergedSubmarines(){
        coast(200, 140, 100);
        Unit sub = idleSub(Tide.lurker, 40, 60);
        step(10);
        assertTrue(sub.hasEffect(Tide.submerged), "the sub was not submerged");
        Bullet mine = TurretBullets.mine(60f, 24f, 0f).create(null, Team.sharded, 40 * 8f, 60 * 8f, 0f);
        step(30);
        assertFalse(mine.isAdded() && mine.type instanceof MineBulletType, "the mine did not go off under the sub");
        assertTrue(sub.health < sub.maxHealth, "the mine did not hurt the sub");
    }

    @Test
    void submarinesSurfaceToAttackAndANuclearOneNeverDoes(){
        coast(200, 140, 100);
        Unit lurker = idleSub(Tide.lurker, 40, 100), abyss = idleSub(Tide.abyss, 70, 100);
        boolean surfaced = false, nuclearSurfaced = false;
        for(int i = 0; i < 30; i++){
            lurker.isShooting = abyss.isShooting = true;
            step(1);
            surfaced |= !lurker.hasEffect(Tide.submerged);
            nuclearSurfaced |= !abyss.hasEffect(Tide.submerged);
        }
        lurker.isShooting = false;
        step(180);
        assertTrue(surfaced, "the Lurker did not surface to attack");
        assertTrue(lurker.hasEffect(Tide.submerged), "the Lurker did not dive again after attacking");
        assertFalse(nuclearSurfaced, "the nuclear Abyss surfaced");
    }

    @Test
    void submarinesOnlyComeFromSpawnPointsOnWater(){
        coast(200, 140, 100);
        world.tile(20, 130).setOverlay(Blocks.spawn);
        world.tile(150, 130).setOverlay(Blocks.spawn);
        spawner.reset();
        Seq<SpawnGroup> subs = FactionWaves.subWaves();
        int water = world.tile(20, 130).pos();
        assertEquals(3, subs.size, "sub groups for the one water spawn");
        assertTrue(subs.allMatch(g -> g.spawn == water), "a sub group is not pinned to the water spawn");
        assertTrue(subs.contains(g -> g.type == Tide.abyss && g.effect == StatusEffects.boss), "no Abyss boss");
    }
}
