package eclipse.content.logistics;

import arc.math.geom.*;
import arc.struct.*;
import eclipse.content.logistics.ControlledSplitter.*;
import eclipse.content.logistics.FilterRouter.*;
import eclipse.content.logistics.LogisticsBuffer.*;
import eclipse.content.logistics.advanceditemfilter.*;
import eclipse.content.logistics.batchgate.*;
import eclipse.content.logistics.liquidanalyzer.*;
import eclipse.content.logistics.prioritymerger.PriorityMerger.*;
import eclipse.content.logistics.smartunloader.*;
import eclipse.content.transport.conveyors.*;
import eclipse.content.transport.polymerliquidblocks.*;
import eclipse.test.*;
import mindustry.content.*;
import mindustry.entities.*;
import mindustry.gen.*;
import mindustry.logic.*;
import mindustry.type.*;
import org.junit.jupiter.api.*;

import static eclipse.content.logistics.advanceditemfilter.AdvancedItemFilterDefinition.*;
import static eclipse.content.logistics.batchgate.BatchGateDefinition.*;
import static eclipse.content.logistics.controlledsplitter.ControlledSplitterDefinition.*;
import static eclipse.content.logistics.distributionhub.DistributionHub.*;
import static eclipse.content.logistics.industriallogisticsbuffer.IndustrialLogisticsBuffer.*;
import static eclipse.content.logistics.linebalancer.LineBalancer.*;
import static eclipse.content.logistics.liquidanalyzer.LiquidAnalyzerDefinition.*;
import static eclipse.content.logistics.liquidbalancer.LiquidBalancer.*;
import static eclipse.content.logistics.liquidoverflowvalve.LiquidOverflowValve.*;
import static eclipse.content.logistics.prioritymerger.PriorityMergerDefinition.*;
import static eclipse.content.logistics.reservevalve.ReserveValve.*;
import static eclipse.content.logistics.smalllogisticsbuffer.SmallLogisticsBuffer.*;
import static eclipse.content.logistics.smartunloader.SmartUnloaderDefinition.*;
import static eclipse.content.logistics.threewaysorter.ThreeWaySorter.*;
import static eclipse.test.TestGame.*;
import static mindustry.Vars.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * ECLIPSE's routing blocks send each item where they are set to, hold what can't leave without losing or copying
 * anything, and keep to their speed. Blocks face east: items come in from the west, the front is east, left is north and
 * right is south. Items are fed in from a script, like the head of a belt: a refused item waits at the front of the line.
 */
class LogisticsTest{
    /** Set after boot: content doesn't exist when the class loads. */
    static Item cu, pb, gr, si, ti;

    @BeforeAll
    static void boot(){
        TestGame.boot();
        cu = Items.copper;
        pb = Items.lead;
        gr = Items.graphite;
        si = Items.silicon;
        ti = Items.titanium;
    }

    /** A line of items waiting to go into a block, as from a belt ending at `from` (an empty item source: it gives nothing itself). */
    static final class Line{
        final Building target, from;
        final Seq<Item> queue = new Seq<>();

        Line(Building target, int fromX, int fromY){
            this.target = target;
            this.from = place(Blocks.itemSource, fromX, fromY);
        }

        /** `rounds` of the items, interleaved: a, b, c, a, b, c... */
        Line load(int rounds, Item... items){
            for(int i = 0; i < rounds; i++) queue.addAll(items);
            return this;
        }

        void offer(){
            for(int k = 0; k < 4 && queue.any() && target.acceptItem(from, queue.first()); k++) target.handleItem(from, queue.remove(0));
        }
    }

    static void run(int ticks, Line... lines){
        for(int i = 0; i < ticks; i++){
            for(Line l : lines) l.offer();
            step(1);
        }
    }

    /** Where one output goes: a fast conveyor from (x, y) in the given direction into a container; counts both. */
    record Sink(Building conveyor, Building box){
        int count(Item item){
            return conveyor.items.get(item) + box.items.get(item);
        }

        int total(){
            return conveyor.items.total() + box.items.total();
        }
    }

    static Sink sink(int x, int y, int rotation){
        Building conveyor = place(Conveyors.surgeConveyor, x, y, rotation);
        Point2 d = Geometry.d4(rotation);
        //a 2x2 container covers (x, y) to (x + 1, y + 1) of its tile: put its near edge against the conveyor's end
        int bx = x + d.x + (d.x < 0 ? -1 : 0), by = y + d.y + (d.y < 0 ? -1 : 0);
        return new Sink(conveyor, place(Blocks.container, bx, by));
    }

    /** The three-way sorter's rule: each item to a side (0 front, 1 left, 3 right); null leaves a rule empty. */
    static void sortRules(FilterBuild b, Item a, int sideA, Item bItem, int sideB, Item c, int sideC){
        b.configure(new Point2(0, a == null ? -1 : a.id));
        b.configure(new Point2(10, sideA));
        b.configure(new Point2(1, bItem == null ? -1 : bItem.id));
        b.configure(new Point2(11, sideB));
        b.configure(new Point2(2, c == null ? -1 : c.id));
        b.configure(new Point2(12, sideC));
    }

    // ---- Three-Way Item Sorter ----

    @Test
    void theSorterSendsEachItemToItsSide(){
        world(30, 30);
        FilterBuild sorter = (FilterBuild)place(threeWaySorter, 10, 10, 0);
        sortRules(sorter, cu, 1, pb, 0, gr, 3);
        Sink left = sink(10, 11, 1), front = sink(11, 10, 0), right = sink(10, 9, 3);
        run(600, new Line(sorter, 9, 10).load(30, cu, pb, gr));
        assertEquals(30, left.count(cu), "copper on the left");
        assertEquals(30, front.count(pb), "lead to the front");
        assertEquals(30, right.count(gr), "graphite on the right");
        assertEquals(90, left.total() + front.total() + right.total(), "items delivered in all");
    }

    @Test
    void aBlockedSideHoldsItsItemWithoutLosingAnything(){
        world(30, 30);
        FilterBuild sorter = (FilterBuild)place(threeWaySorter, 10, 10, 0);
        sortRules(sorter, cu, 1, pb, 0, gr, 3);
        Sink left = sink(10, 11, 1), front = sink(11, 10, 0);
        place(Blocks.copperWall, 10, 9); //graphite's side
        Line line = new Line(sorter, 9, 10).load(30, cu, pb, gr);
        run(600, line);
        assertEquals(0, left.count(gr) + front.count(gr), "graphite went to the wrong side");
        assertEquals(90, left.total() + front.total() + sorter.items.total() + line.queue.size, "items lost or copied");
        assertSame(gr, line.queue.first(), "the blocked graphite should wait at the head of the line");
    }

    @Test
    void itemsWithoutARuleGoToTheFallbackSide(){
        world(30, 30);
        FilterBuild sorter = (FilterBuild)place(threeWaySorter, 10, 10, 0);
        sortRules(sorter, cu, 1, null, 0, null, 3);
        sorter.configure(new Point2(20, 3)); //fallback: right
        Sink right = sink(10, 9, 3);
        run(400, new Line(sorter, 9, 10).load(20, ti));
        assertEquals(20, right.count(ti), "titanium on the fallback side");
    }

    @Test
    void sidesTurnWithTheSorter(){
        //facing north, items come from the south and left is west
        world(30, 30);
        FilterBuild sorter = (FilterBuild)place(threeWaySorter, 10, 10, 1);
        sortRules(sorter, cu, 1, null, 0, null, 3);
        Sink west = sink(9, 10, 2);
        run(400, new Line(sorter, 10, 9).load(20, cu));
        assertEquals(20, west.count(cu), "copper to the west");
    }

    @Test
    void theSorterPassesAtMostThirtyItemsASecond(){
        world(30, 30);
        FilterBuild sorter = (FilterBuild)place(threeWaySorter, 10, 10, 0);
        sortRules(sorter, cu, 0, null, 1, null, 3);
        Sink front = sink(11, 10, 0);
        Line line = new Line(sorter, 9, 10).load(1000, cu);
        run(60 * 3, line); //warm up
        int before = front.total();
        run(60 * 5, line);
        assertEquals(30f, (front.total() - before) / 5f, 30f * 0.08f, "items per second");
    }

    // ---- Priority Merger ----

    @Test
    void aPriorityMergerHoldsTheLowerPriorityLineBack(){
        world(30, 30);
        Building merger = place(priorityMerger, 10, 10, 0);
        Sink out = sink(11, 10, 0);
        run(600, new Line(merger, 9, 10).load(500, cu), new Line(merger, 10, 11).load(500, pb));
        assertTrue(out.count(cu) > 0, "nothing from the back");
        assertEquals(0, out.count(pb), "the left line wasn't held back while the back had items");
    }

    @Test
    void roundRobinGivesBothLinesEqualTurns(){
        world(30, 30);
        MergerBuild merger = (MergerBuild)place(priorityMerger, 10, 10, 0);
        merger.configure(1);
        Sink out = sink(11, 10, 0);
        run(600, new Line(merger, 9, 10).load(500, cu), new Line(merger, 10, 11).load(500, pb));
        assertEquals(1f, out.count(cu) / (float)Math.max(out.count(pb), 1), 0.05f, () -> "back " + out.count(cu) + " against left " + out.count(pb));
    }

    // ---- Controlled Splitter and Line Balancer ----

    @Test
    void aControlledSplitterSplitsEvenly(){
        world(30, 30);
        Building splitter = place(controlledSplitter, 10, 10, 0);
        Sink[] out = {sink(10, 11, 1), sink(11, 10, 0), sink(10, 9, 3)};
        run(60 * 20, new Line(splitter, 9, 10).load(150, cu));
        assertEven(out, 150);
    }

    @Test
    void aWeightedSplitterKeepsItsRatioAndAClosedBranchGetsNothing(){
        //left 2, front off, right 1
        world(30, 30);
        SplitterBuild splitter = (SplitterBuild)place(controlledSplitter, 10, 10, 0);
        splitter.configure(new Point2(9, ControlledSplitter.weighted));
        splitter.configure(new Point2(0, 2));
        splitter.configure(new Point2(1, 0));
        splitter.configure(new Point2(2, 1));
        Sink left = sink(10, 11, 1), front = sink(11, 10, 0), right = sink(10, 9, 3);
        run(60 * 20, new Line(splitter, 9, 10).load(150, cu));
        assertEquals(2f, left.total() / (float)Math.max(right.total(), 1), 0.05f, () -> "left " + left.total() + " against right " + right.total());
        assertEquals(0, front.total(), "items to the closed front");
    }

    @Test
    void aPrioritySplitterFillsItsFirstBranchAndFallsBackWhenItIsBlocked(){
        for(boolean blocked : new boolean[]{false, true}){
            world(30, 30);
            SplitterBuild splitter = (SplitterBuild)place(controlledSplitter, 10, 10, 0);
            splitter.configure(new Point2(9, ControlledSplitter.priority));
            splitter.configure(new Point2(10, 1)); //the front (branch 1) first
            Sink left = sink(10, 11, 1), right = sink(10, 9, 3);
            Sink front = blocked ? null : sink(11, 10, 0);
            if(blocked) place(Blocks.copperWall, 11, 10);
            Line line = new Line(splitter, 9, 10).load(100, cu);
            run(60 * 15, line);
            int sides = left.total() + right.total(), ahead = front == null ? 0 : front.total();
            assertEquals(100, sides + ahead + line.queue.size + splitter.items.total(), "items lost or copied");
            if(blocked) assertEquals(100, sides, "the other branches didn't take over from the blocked front");
            else assertEquals(100, ahead, "the front didn't take everything while it could");
        }
    }

    @Test
    void aLineBalancerSplitsEvenlyAndAroundABlockedBranch(){
        world(30, 30);
        Building balancer = place(lineBalancer, 10, 10, 0);
        place(Blocks.powerSource, 9, 11);
        Sink[] out = {sink(10, 12, 1), sink(12, 10, 0), sink(10, 9, 3)};
        run(60 * 20, new Line(balancer, 9, 10).load(150, cu));
        assertEven(out, 150);

        world(30, 30);
        Building blocked = place(lineBalancer, 10, 10, 0);
        place(Blocks.powerSource, 9, 11);
        Sink north = sink(10, 12, 1), south = sink(10, 9, 3);
        place(Blocks.copperWall, 12, 10);
        Line line = new Line(blocked, 9, 10).load(150, cu);
        run(60 * 20, line);
        assertEquals(150, north.total() + south.total(), "the open branches didn't take everything");
    }

    static void assertEven(Sink[] out, int total){
        int min = Integer.MAX_VALUE, max = 0, sum = 0;
        for(Sink s : out){
            min = Math.min(min, s.total());
            max = Math.max(max, s.total());
            sum += s.total();
        }
        assertEquals(total, sum, "items delivered in all");
        int spread = max - min;
        assertTrue(spread <= 1, () -> "the branches differ by " + spread + " items");
    }

    // ---- Distribution Hub ----

    @Test
    void aDistributionHubRoutesByItemAndSendsTheRestToItsFallback(){
        world(30, 30);
        FilterBuild hub = (FilterBuild)place(distributionHub, 10, 10, 0);
        hub.configure(new Point2(0, cu.id));
        hub.configure(new Point2(10, 1));
        hub.configure(new Point2(1, pb.id));
        hub.configure(new Point2(11, 0));
        hub.configure(new Point2(2, gr.id));
        hub.configure(new Point2(12, 3));
        hub.configure(new Point2(3, si.id));
        hub.configure(new Point2(13, 0));
        hub.configure(new Point2(20, 3));
        place(Blocks.powerSource, 9, 11);
        Sink north = sink(10, 12, 1), east = sink(12, 10, 0), south = sink(10, 9, 3);
        run(60 * 15, new Line(hub, 9, 10).load(40, cu, pb, gr, si, ti));
        assertEquals(40, north.count(cu), "copper north");
        assertEquals(north.count(cu), north.total(), "only copper north");
        assertEquals(80, east.count(pb) + east.count(si), "lead and silicon east");
        assertEquals(east.count(pb) + east.count(si), east.total(), "only lead and silicon east");
        assertEquals(80, south.count(gr) + south.count(ti), "graphite and the unconfigured titanium south");
    }

    // ---- buffers, filter, gate, unloader ----

    @Test
    void aBufferHoldsExactlyItsCapacityAndTheRestWaits(){
        world(30, 30);
        BufferBuild buffer = (BufferBuild)place(smallBuffer, 10, 10, 0);
        place(Blocks.copperWall, 12, 10);
        place(Blocks.copperWall, 12, 11);
        Line line = new Line(buffer, 9, 10).load(200, cu);
        run(600, line);
        assertEquals(60, buffer.items.total(), "held");
        assertEquals(140, line.queue.size, "waiting on the line");

        //a stack dropped in by a player can't push it past its capacity either
        BufferBuild part = (BufferBuild)place(smallBuffer, 20, 20, 0);
        part.items.add(cu, 50);
        assertEquals(10, part.acceptStack(pb, 60, null), "lead taken from a stack of 60 with 50 copper inside");
    }

    @Test
    void anIndustrialBufferKeepsItsReserveAndExportsTheRest(){
        world(30, 30);
        BufferBuild buffer = (BufferBuild)place(industrialBuffer, 10, 10, 0);
        buffer.configure(new Point2(0, cu.id));
        buffer.configure(new Point2(1, 20));
        place(Blocks.powerSource, 9, 11);
        Sink out = sink(12, 10, 0);
        run(60 * 15, new Line(buffer, 9, 10).load(100, cu));
        assertEquals(20, buffer.items.get(cu), "kept");
        assertEquals(80, out.total(), "exported");
    }

    @Test
    void anAdvancedItemFilterSendsListedItemsStraightAndTheRestAside(){
        world(30, 30);
        AdvancedItemFilter.FilterListBuild filter = (AdvancedItemFilter.FilterListBuild)place(advancedItemFilter, 10, 10, 0);
        filter.configure(cu);
        filter.configure(pb);
        Sink front = sink(11, 10, 0), left = sink(10, 11, 1), right = sink(10, 9, 3);
        run(600, new Line(filter, 9, 10).load(20, cu, pb, ti));
        assertEquals(20, front.count(cu), "copper straight on");
        assertEquals(20, front.count(pb), "lead straight on");
        assertEquals(0, front.count(ti), "titanium straight on");
        assertEquals(20, left.count(ti) + right.count(ti), "titanium to the sides");
    }

    @Test
    void aBatchGateReleasesWholeBatchesAndNeverLocksUpWhenMadeSmaller(){
        world(30, 30);
        BatchGate.GateBuild gate = (BatchGate.GateBuild)place(batchGate, 10, 10, 0);
        gate.configure(10);
        Sink out = sink(11, 10, 0);
        run(600, new Line(gate, 9, 10).load(35, cu));
        assertEquals(30, out.total(), "items out (3 batches of 10)");
        assertEquals(5, gate.items.total(), "waiting inside");
        assertEquals(3, gate.batchesReleased, "batches released");

        world(30, 30);
        BatchGate.GateBuild shrunk = (BatchGate.GateBuild)place(batchGate, 10, 10, 0);
        shrunk.configure(20);
        Sink rest = sink(11, 10, 0);
        Line line = new Line(shrunk, 9, 10).load(15, cu);
        run(400, line);
        shrunk.configure(5); //now holds more than one batch
        run(400, line);
        assertEquals(15, rest.total(), "items out after making the batch smaller");
    }

    @Test
    void aSmartUnloaderTakesOnlyTheSelectedItems(){
        world(30, 30);
        Building box = place(Blocks.container, 10, 10);
        box.items.add(cu, 50);
        box.items.add(pb, 50);
        box.items.add(ti, 50);
        SmartUnloader.UnloaderBuild unloader = (SmartUnloader.UnloaderBuild)place(smartUnloader, 12, 10);
        unloader.configure(cu);
        unloader.configure(pb);
        Sink out = sink(13, 10, 0);
        step(600);
        assertEquals(0, out.count(ti), "titanium unloaded");
        assertTrue(out.count(cu) > 0 && out.count(pb) > 0, "both selected items should be unloaded");
        assertEquals(100, out.count(cu) + out.count(pb) + box.items.get(cu) + box.items.get(pb), "items lost or copied");
    }

    // ---- Flow Meter ----

    @Test
    void aFlowMeterShowsWhatReallyArrivesWithoutSlowingTheBelt(){
        //two titanium belts from a source into a vault, one with a meter in the middle
        world(30, 20);
        Building[] vaults = new Building[2];
        eclipse.content.logistics.flowmeter.FlowMeter.FlowBuild meter = null;
        for(int r = 0; r < 2; r++){
            int y = 5 + r * 6;
            itemSource(4, y, cu);
            for(int i = 0; i < 7; i++){
                if(r == 0 && i == 3) meter = (eclipse.content.logistics.flowmeter.FlowMeter.FlowBuild)place(eclipse.content.logistics.flowmeter.FlowMeterDefinition.flowMeter, 5 + i, y, 0);
                else place(Blocks.titaniumConveyor, 5 + i, y, 0);
            }
            vaults[r] = place(Blocks.vault, 13, y);
        }
        int window = eclipse.content.logistics.flowmeter.FlowMeter.window;
        step(60 * (20 - window));
        int before = vaults[0].items.get(cu);
        step(60 * window);
        float real = (vaults[0].items.get(cu) - before) / (float)window;
        assertTrue(meter.rate() > 0f, "the meter shows nothing");
        assertEquals(real, meter.rate(), 0.4f, "the meter's reading against what arrived");
        assertTrue(vaults[0].items.get(cu) >= vaults[1].items.get(cu) - 2, "the meter slowed its belt down");
    }

    @Test
    void logicReadsAFlowMeterPerItemAndInTotal(){
        //copper from behind and lead from the side, each through a slow belt so neither fills the line alone
        world(30, 20);
        itemSource(3, 10, cu);
        place(Blocks.conveyor, 4, 10, 0);
        itemSource(6, 8, pb);
        place(Blocks.conveyor, 6, 9, 1);
        for(int i = 0; i < 3; i++) place(Blocks.titaniumConveyor, 5 + i, 10, 0);
        Building meter = place(eclipse.content.logistics.flowmeter.FlowMeterDefinition.flowMeter, 8, 10, 0);
        place(Blocks.titaniumConveyor, 9, 10, 0);
        place(Blocks.itemVoid, 10, 10);
        step(60 * 20);
        double copper = meter.sense(cu), lead = meter.sense(pb), total = meter.sense(LAccess.totalItems);
        assertTrue(copper > 0 && lead > 0, () -> "copper " + copper + " and lead " + lead + " a second: both should show");
        assertEquals(total, copper + lead, 0.01, "per-item rates against the total");
        assertEquals(0, meter.sense(ti), "titanium shown on a belt without titanium");
    }

    // ---- liquids ----

    @Test
    void anOverflowValveFillsTheFrontFirstThenTheSide(){
        world(30, 30);
        place(liquidOverflowValve, 10, 10, 0);
        liquidSource(9, 10, Liquids.water);
        Building deadEnd = place(Blocks.liquidRouter, 11, 10);
        place(Blocks.copperWall, 12, 10);
        place(Blocks.copperWall, 11, 11);
        place(Blocks.copperWall, 11, 9);
        Building side = place(Blocks.liquidRouter, 10, 11);
        step(60 * 10);
        assertTrue(deadEnd.liquids.get(Liquids.water) >= deadEnd.block.liquidCapacity * 0.95f, "the front isn't full");
        assertTrue(side.liquids.get(Liquids.water) > 0f, "nothing overflowed to the side");
    }

    @Test
    void aLiquidAnalyzerPassesLiquidStraightThroughAndMeasuresIt(){
        world(30, 30);
        Building analyzer = place(liquidAnalyzer, 10, 10, 0);
        liquidSource(9, 10, Liquids.water);
        //the front through two conduits into a tank; a single router on the side
        place(Blocks.conduit, 11, 10, 0);
        place(Blocks.conduit, 12, 10, 0);
        Building front = place(Blocks.liquidTank, 14, 10), side = place(Blocks.liquidRouter, 10, 11);
        step(60 * 10);
        assertTrue(front.liquids.get(Liquids.water) > 0f, "no water went through");
        assertEquals(0f, side.liquids.get(Liquids.water), "water leaked to the side");
        double rate = analyzer.sense(Liquids.water), total = analyzer.sense(LAccess.totalLiquids);
        assertTrue(rate > 0d, "reads no water per second");
        assertEquals(rate, total, 0.01d, "water per second against the total");
        assertSame(Liquids.water, ((LiquidAnalyzer.AnalyzerBuild)analyzer).last, "the liquid it names");
    }

    @Test
    void aSelfSealingConduitHoldsItsLiquidAtAnOpenEndAndHeals(){
        world(30, 30);
        Building sealed = place(PolymerLiquidBlocks.selfSealingConduit, 10, 10, 0);
        liquidSource(9, 10, Liquids.water);
        place(Blocks.conduit, 10, 14, 0); //a plain conduit beside it, to show spills are seen
        liquidSource(9, 14, Liquids.water);
        sealed.health = sealed.maxHealth() / 2f;
        step(60 * 24);
        assertNull(Puddles.get(world.tile(11, 10)), "spilled at its open end");
        assertNotNull(Puddles.get(world.tile(11, 14)), "the plain conduit didn't spill, so spills can't be seen here");
        assertTrue(sealed.liquids.get(Liquids.water) > 0f, "holds no water");
        assertTrue(sealed.health >= sealed.maxHealth() * 0.6f, "didn't heal");
    }

    @Test
    void aLiquidBalancerSplitsTheFlowEvenly(){
        //a conduit to a tank on the left, the front and the right, read before any fills up
        world(30, 30);
        place(liquidBalancer, 10, 10, 0);
        liquidSource(9, 10, Liquids.water);
        place(Blocks.conduit, 10, 11, 1);
        place(Blocks.conduit, 11, 10, 0);
        place(Blocks.conduit, 10, 9, 3);
        Building[] tanks = {place(Blocks.liquidTank, 10, 13), place(Blocks.liquidTank, 13, 10), place(Blocks.liquidTank, 10, 7)};
        step(60 * 3);
        float a = tanks[0].liquids.get(Liquids.water), b = tanks[1].liquids.get(Liquids.water), c = tanks[2].liquids.get(Liquids.water);
        float max = Math.max(a, Math.max(b, c)), min = Math.min(a, Math.min(b, c));
        assertTrue(max > 0f && (max - min) / max <= 0.02f, () -> "flow to left, front and right: " + a + " / " + b + " / " + c);
    }

    @Test
    void aReserveValveDrainsATankOnlyDownToItsLevel(){
        world(30, 30);
        Building tank = place(Blocks.liquidTank, 10, 10);
        tank.liquids.add(Liquids.water, tank.block.liquidCapacity);
        LiquidValve.ValveBuild valve = (LiquidValve.ValveBuild)place(reserveValve, 12, 10, 0);
        valve.configure(50);
        place(Blocks.liquidVoid, 13, 10);
        step(60 * 24);
        float fill = tank.liquids.get(Liquids.water) / tank.block.liquidCapacity;
        assertEquals(0.5f, fill, 0.02f, "how full the tank was left");
    }
}
