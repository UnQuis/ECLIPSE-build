package eclipse.systems;

import arc.struct.*;
import arc.util.*;
import eclipse.content.augments.closedloopprocessing.*;
import eclipse.content.machines.RecipeCrafter.*;
import eclipse.content.machines.flarestack.*;
import eclipse.test.*;
import mindustry.content.*;
import mindustry.game.*;
import mindustry.gen.*;
import org.junit.jupiter.api.*;

import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static eclipse.test.TestGame.*;
import static mindustry.Vars.*;
import static org.junit.jupiter.api.Assertions.*;

/** One-time milestone messages, stored per team in the save, and the Zero Discharge milestone. */
class MilestonesTest{

    @BeforeAll
    static void boot(){
        TestGame.boot();
    }

    @Test
    void anOlderSaveRecordsWhatItHasSilentlyAndANewMilestoneIsAnnouncedOnce(){
        world(20, 20);
        place(Blocks.container, 5, 5).items.add(copperGear, 1);
        //a save from before milestones: everything it already has is recorded without a message
        assertTrue(Milestones.check(Team.sharded).isEmpty(), "an older save got messages at once");
        assertTrue(Milestones.has(Team.sharded, "gears"), "the gears it holds weren't recorded");
        place(Blocks.container, 8, 8).items.add(titaniumRod, 1);
        Seq<String> fresh = Milestones.check(Team.sharded);
        assertEquals(Seq.with("titanium-parts"), fresh, "announced after making a titanium rod");
        assertTrue(Milestones.check(Team.sharded).isEmpty(), "a milestone was announced twice");
    }

    @Test
    void eachTeamHasItsOwnMilestones(){
        world(10, 10);
        String own = Milestones.tag(Team.sharded), other = Milestones.tag(Team.crux);
        assertEquals(Milestones.tag, own, "the player's team keeps the plain tag older saves use");
        assertNotEquals(own, other, "two teams share one tag");
        state.rules.tags.put(other, "gears,superalloy");
        Milestones.check(Team.sharded);
        assertEquals("gears,superalloy", state.rules.tags.get(other), "one team's check changed another team's milestones");
    }

    @Test
    void flaringResetsZeroDischargeAndTenCleanMinutesGiveItsModule(){
        world(40, 30);
        Building core = place(Blocks.coreShard, 3, 3);
        RecipeBuild flare = (RecipeBuild)place(FlareStack.flareStack, 20, 10);
        place(Blocks.powerSource, 21, 10);
        for(int i = 0; i < 200; i++){
            flare.liquids.add(Liquids.hydrogen, 1f);
            step(1);
        }
        assertTrue(ZeroDischarge.cleanTime(Team.sharded) <= 70f, () -> "flaring didn't count: clean for " + ZeroDischarge.cleanTime(Team.sharded) + " ticks");

        flare.tile.setNet(Blocks.air);
        for(int i = 0; i < 30; i++) ZeroDischarge.acidCraft(Team.sharded);
        int before = core.items.get(ClosedLoopProcessing.closedLoopProcessing);
        Time.setDeltaProvider(() -> 120f); //ten minutes in 620 ticks
        try{
            step(620);
        }finally{
            Time.setDeltaProvider(() -> 1f);
        }
        assertEquals(1, core.items.get(ClosedLoopProcessing.closedLoopProcessing) - before, () -> "Closed-Loop Processing modules given (clean " + ZeroDischarge.cleanTime(Team.sharded) + " ticks)");
        assertTrue(Milestones.has(Team.sharded, ZeroDischarge.id), "the milestone wasn't recorded");
    }
}
