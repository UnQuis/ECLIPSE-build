package eclipse.systems;

import eclipse.test.*;
import mindustry.content.*;
import mindustry.game.*;
import mindustry.gen.*;
import mindustry.world.*;
import mindustry.world.blocks.defense.turrets.Turret.*;
import org.junit.jupiter.api.*;

import static eclipse.content.materials.copper.Copper.*;
import static eclipse.test.TestGame.*;
import static mindustry.Vars.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Enemy bases on attack maps feed their turrets straight from their drills, with no refinery between: their drills mine
 * the metal, while the player's still mine the mineral (regression, 1.2.2).
 */
class EnemyMiningTest{

    @BeforeAll
    static void boot(){
        TestGame.boot();
    }

    @Test
    void anEnemyBasesDrillFeedsItsTurretWhileThePlayersDrillMinesTheMineral(){
        world(30, 30);
        for(Tile t : world.tiles) t.setOverlay(Blocks.oreCopper);
        state.rules.attackMode = true;
        state.rules.waveTeam = Team.crux;
        place(Blocks.mechanicalDrill, 10, 10, 0, Team.crux);
        TurretBuild duo = (TurretBuild)place(Blocks.duo, 12, 10, 0, Team.crux);
        Building playerDrill = place(Blocks.mechanicalDrill, 10, 20);
        step(1200);
        assertTrue(duo.totalAmmo > 0, "the enemy Duo got no ammo from its drill");
        assertTrue(playerDrill.items.get(chalcocite) > 0, () -> "the player's drill holds " + playerDrill.items);
        assertEquals(0, playerDrill.items.get(Items.copper), "the player's drill mined the metal");
    }

    @Test
    void mineralsAlreadyInAnEnemyBaseTurnIntoMetalOnLoad(){
        //sectors saved with 1.2.0 or 1.2.1 hold minerals their turrets can't use
        world(30, 30);
        state.rules.attackMode = true;
        state.rules.waveTeam = Team.crux;
        Building stock = place(Blocks.container, 5, 5, 0, Team.crux);
        stock.items.add(chalcocite, 10);
        EnemyMining.refineEnemyStock();
        assertEquals(0, stock.items.get(chalcocite), "chalcocite left in the enemy container");
        assertEquals(10, stock.items.get(Items.copper), "copper in the enemy container");
    }
}
