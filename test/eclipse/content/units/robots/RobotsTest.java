package eclipse.content.units.robots;

import arc.struct.*;
import eclipse.content.support.robotdispatchhub.*;
import eclipse.content.support.robotdispatchhub.RobotHub.*;
import eclipse.test.*;
import mindustry.content.*;
import mindustry.game.*;
import mindustry.gen.*;
import mindustry.world.blocks.units.*;
import org.junit.jupiter.api.*;

import static eclipse.content.materials.titanium.Titanium.*;
import static eclipse.content.support.robotdispatchhub.RobotDispatchHub.*;
import static eclipse.content.units.robots.Robots.*;
import static eclipse.test.TestGame.*;
import static org.junit.jupiter.api.Assertions.*;

/** Robots from the Robot Dispatch Hub: logistics, repair and shield drones. */
class RobotsTest{

    @BeforeAll
    static void boot(){
        TestGame.boot();
    }

    /** A powered hub at (30, 30) holding 10 titanium rods, and a core (units only find a team that has one). */
    static HubBuild hub(){
        world(60, 60);
        place(Blocks.coreShard, 5, 5);
        HubBuild hub = (HubBuild)place(robotHub, 30, 30);
        place(Blocks.powerSource, 28, 30);
        hub.items.add(titaniumRod, 10);
        return hub;
    }

    @Test
    void aLogisticsDroneMovesItemsWithoutLosingOrCopyingAnyAndWithinItsCapacity(){
        HubBuild hub = hub();
        Building from = place(Blocks.container, 38, 36), to = place(Blocks.container, 46, 36);
        from.items.add(Items.copper, 200);
        Unit carrier = logisticsDrone.spawn(Team.sharded, 30 * 8f, 33 * 8f);
        step(30); //robots sign in to the hub first
        int slot = hub.slotOf(carrier);
        assertNotEquals(-1, slot, "the drone didn't sign in to the hub");
        hub.configure(IntSeq.with(RobotHub.opSource, slot, from.pos()));
        hub.configure(IntSeq.with(RobotHub.opDest, slot, to.pos()));
        hub.configure(IntSeq.with(RobotHub.opItem, slot, Items.copper.id));
        int most = 0;
        for(int i = 0; i < 60 * 24; i++){
            step(1);
            most = Math.max(most, carrier.stack.amount);
        }
        int moved = to.items.get(Items.copper), carried = carrier.stack.item == Items.copper ? carrier.stack.amount : 0;
        assertTrue(moved > 0, "nothing delivered");
        assertEquals(200, moved + from.items.get(Items.copper) + carried, "copper in all");
        assertTrue(most <= logisticsDrone.itemCapacity, "carried more than its capacity");
    }

    @Test
    void aRepairDroneRepairsItsTargetWithExactlyTheRodsItPaidFor(){
        HubBuild hub = hub();
        Building wall = place(Blocks.titaniumWall, 36, 24);
        wall.health = wall.maxHealth * 0.4f;
        Unit fixer = repairDrone.spawn(Team.sharded, 27 * 8f, 27 * 8f);
        step(30);
        int slot = hub.slotOf(fixer);
        assertNotEquals(-1, slot, "the drone didn't sign in to the hub");
        hub.configure(IntSeq.with(RobotHub.opTarget, slot, wall.pos()));
        step(60 * 24);
        assertEquals(wall.maxHealth, wall.health, 0.01f, "the wall's health");
        //what the rods paid for is either in the wall or still charged in the slot
        float healed = wall.maxHealth * 0.6f, paid = (10 - hub.items.get(titaniumRod)) * ((RobotHub)robotHub).healthPerStock;
        assertEquals(paid, healed + hub.slotData[slot].repairCharge, 0.5f, "repair paid against repair done and charge left");
    }

    @Test
    void aShieldDronesShieldsStayUnderItsCapAndVanishWithIt(){
        hub();
        Unit shielder = shieldDrone.spawn(Team.sharded, 33 * 8f, 27 * 8f);
        Seq<Unit> squad = new Seq<>();
        for(int i = 0; i < 3; i++){
            Unit u = UnitTypes.mono.create(Team.sharded);
            u.set((22 + i) * 8f, 38 * 8f);
            u.apply(StatusEffects.unmoving, 1e9f);
            u.add();
            squad.add(u);
        }
        step(60 * 18);
        float most = squad.max(u -> u.shield).shield;
        assertTrue(most > 0f, "the squad got no shield");
        assertTrue(most <= RobotAI.shieldCap + 0.01f, "a shield above the drone's cap");
        shielder.kill();
        step(60);
        assertEquals(0f, squad.max(u -> u.shield).shield, 0.01f, "shields stayed after the drone was destroyed");
    }

    @Test
    void robotsAreBuiltInTheAirFactoryAndHubsAreForgottenOnAMapChange(){
        Seq<UnitFactory.UnitPlan> plans = ((UnitFactory)Blocks.airFactory).plans;
        assertTrue(plans.contains(p -> p.unit == logisticsDrone) && plans.contains(p -> p.unit == repairDrone) && plans.contains(p -> p.unit == shieldDrone), "a robot is missing from the air factory");
        hub();
        world(20, 20);
        assertTrue(RobotHub.all.isEmpty(), "hubs from the old map are still registered");
    }
}
