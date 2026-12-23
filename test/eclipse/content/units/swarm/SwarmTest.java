package eclipse.content.units.swarm;

import arc.math.*;
import arc.math.geom.*;
import eclipse.content.materials.biochemistry.*;
import eclipse.content.turrets.*;
import eclipse.test.*;
import mindustry.content.*;
import mindustry.game.*;
import mindustry.gen.*;
import mindustry.type.*;
import org.junit.jupiter.api.*;

import static eclipse.test.TestGame.*;
import static mindustry.Vars.*;
import static org.junit.jupiter.api.Assertions.*;

/** The Swarm: biological machines that grow an exoskeleton, regenerate, split, lay eggs and leave chitin. */
class SwarmTest{

    @BeforeAll
    static void boot(){
        TestGame.boot();
    }

    static Unit spawn(UnitType type, Team team, float x, float y){
        Unit u = type.create(team);
        u.set(x * 8f, y * 8f);
        u.add();
        return u;
    }

    @Test
    void theExoskeletonGrowsOnlyAtFullHealthTakesDamageFirstAndAcidStopsIt(){
        world(40, 40);
        Unit mite = spawn(Swarm.mite, Team.crux, 20, 20);
        mite.health = mite.maxHealth - 30f;
        step(60);
        assertEquals(0f, mite.shield, "it grew while the unit was hurt");
        step(60 * 12);
        assertEquals(30f, mite.shield, 0.01f, "a Mite's full exoskeleton");
        assertTrue(mite.hasEffect(Swarm.exoskeleton), "no Exoskeleton status while it holds");
        float health = mite.health;
        mite.damage(10f);
        assertEquals(22f, mite.shield, 0.05f, "10 damage should take 8 off the exoskeleton");
        assertEquals(health, mite.health, 0.001f, "damage reached health through the exoskeleton");
        mite.shield = 0f;
        mite.apply(Munitions.etched, 60f * 5f);
        step(120);
        assertEquals(0f, mite.shield, "it grew under acid");
    }

    @Test
    void aBroodRegeneratesAndBurstsIntoFourMites(){
        world(60, 60);
        Unit brood = spawn(Swarm.brood, Team.crux, 30, 30);
        brood.apply(StatusEffects.unmoving, 60f * 600f);
        brood.apply(StatusEffects.disarmed, 60f * 600f);
        brood.damagePierce(400f);
        float hurt = brood.health;
        step(120);
        assertTrue(brood.health > hurt, "the brood did not regenerate");
        int mites = Groups.unit.count(u -> u.type == Swarm.mite);
        brood.kill();
        step(20);
        assertEquals(4, Groups.unit.count(u -> u.type == Swarm.mite) - mites, "mites from a killed brood");
    }

    @Test
    void aBehemothsEggsCantMoveTakeDoubleDamageAndHatch(){
        world(60, 60);
        place(Blocks.coreShard, 5, 5); //a team only counts as a target while it has a core
        Unit behemoth = spawn(Swarm.behemoth, Team.crux, 30, 30);
        spawn(UnitTypes.dagger, Team.sharded, 30, 50);
        Unit egg = null;
        for(int i = 0; i < 60 * 7 && egg == null; i++){
            step(1);
            egg = Groups.unit.find(u -> u.type == Swarm.mite);
        }
        assertNotNull(egg, "the Behemoth laid no Mite");
        behemoth.remove(); //so nothing but the egg's own legs could move it
        assertTrue(egg.hasEffect(Swarm.incubating), "the Mite was not laid as an egg");
        egg.shield = 0f; //its exoskeleton starts growing at once
        float health = egg.health;
        egg.damage(10f);
        assertTrue(health - egg.health >= 19.9f, "an egg should take double damage");
        //push it as its AI does, at its own speed (which carries its statuses)
        float x = egg.x, y = egg.y;
        for(int i = 0; i < 60; i++){
            egg.movePref(new Vec2(0f, egg.speed()));
            step(1);
        }
        assertTrue(Mathf.dst(x, y, egg.x, egg.y) <= 1f, "the egg moved");
        step(60 * 3);
        assertFalse(egg.hasEffect(Swarm.incubating), "it never hatched");
    }

    @Test
    void scrabbasClawsCrushSeveralWallsAndItsStingerSapsAUnit(){
        world(60, 60);
        for(int x = 28; x <= 32; x++) for(int y = 34; y <= 36; y++) place(Blocks.copperWall, x, y);
        Unit scrabba = spawn(Swarm.scrabba, Team.crux, 30, 31.4f); //pressed against the wall line, as it walks up to walls
        scrabba.rotation = 90f;
        step(60 * 3);
        int hurt = 0;
        for(int x = 28; x <= 32; x++) for(int y = 34; y <= 36; y++){
            Building b = world.build(x, y);
            if(b == null || b.health < b.maxHealth) hurt++;
        }
        assertTrue(hurt >= 4, "the claws hit only " + hurt + " walls: they should crush an area");

        world(60, 60);
        place(Blocks.coreShard, 5, 5);
        spawn(Swarm.scrabba, Team.crux, 30, 30);
        Unit prey = spawn(UnitTypes.fortress, Team.sharded, 30, 37);
        boolean sapped = false;
        for(int i = 0; i < 60 * 3 && !sapped; i++){
            step(1);
            sapped = prey.hasEffect(StatusEffects.sapped);
        }
        assertTrue(sapped, "the stinger did not sap its target");
    }

    @Test
    void swarmUnitsKilledNearACoreGiveItChitin(){
        world(120, 30);
        Building core = place(Blocks.coreShard, 10, 15);
        Item chitin = Biochemistry.chitin;
        Swarm.behemoth.spawn(Team.crux, 30 * 8f, 15 * 8f).destroy();
        int near = core.items.get(chitin);
        assertTrue(near > 0, "a Behemoth killed 20 blocks away gave no chitin");
        Swarm.mite.spawn(Team.crux, 100 * 8f, 15 * 8f).destroy();
        assertEquals(near, core.items.get(chitin), "a Mite killed 90 blocks away gave chitin");
    }
}
