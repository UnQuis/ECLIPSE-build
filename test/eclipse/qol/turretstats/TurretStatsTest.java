package eclipse.qol.turretstats;

import eclipse.test.*;
import mindustry.content.*;
import mindustry.game.*;
import mindustry.gen.*;
import org.junit.jupiter.api.*;

import static eclipse.test.TestGame.*;
import static org.junit.jupiter.api.Assertions.*;

/** Turret statistics (every turret, vanilla too): damage counted is the health the targets lost, kills are counted. */
class TurretStatsTest{

    @BeforeAll
    static void boot(){
        TestGame.boot();
    }

    /** An enemy dagger that never moves or fights back. */
    static Unit target(int x, int y, float health){
        Unit u = UnitTypes.dagger.create(Team.crux);
        u.set(x * 8f, y * 8f);
        u.apply(StatusEffects.unmoving, 60f * 600f);
        u.apply(StatusEffects.disarmed, 60f * 600f);
        u.maxHealth = u.health = health;
        u.add();
        return u;
    }

    @Test
    void damageCountedIsTheHealthTheTargetLost(){
        world(40, 40);
        Building duo = place(Blocks.duo, 20, 10);
        itemSource(19, 10, Items.graphite);
        Unit tough = target(20, 16, 1e6f);
        step(60 * 10);
        TurretStats.Stats stats = TurretStats.get(duo);
        float lost = tough.maxHealth - tough.health;
        assertTrue(lost > 0f, "the Duo never hit");
        assertEquals(lost, stats.damage, 1f, "damage counted");
        assertTrue(stats.dps() > 0f, "no damage per second while firing");
        assertEquals(0, stats.kills, "a kill counted on a survivor");
    }

    @Test
    void killsAreCounted(){
        world(40, 40);
        Building duo = place(Blocks.duo, 20, 10);
        itemSource(19, 10, Items.graphite);
        Unit[] weak = {target(19, 16, UnitTypes.dagger.health), target(20, 16, UnitTypes.dagger.health), target(21, 16, UnitTypes.dagger.health)};
        step(60 * 20);
        for(Unit u : weak) assertTrue(u.dead, "a target survived 20 s of fire");
        assertEquals(3, TurretStats.get(duo).kills, "kills counted");
    }
}
