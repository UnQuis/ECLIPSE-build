package eclipse.qol.common;

import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

/** The rolling sums behind the Flow Meter and Liquid Analyzer. Plain logic: no game needed. */
class RollingSumTest{

    @Test
    void anAmountCountsForItsWindowThenDropsOut(){
        RollingSum sum = new RollingSum(5, 30f, 1);
        sum.add(0, 5f, 0);
        assertEquals(5f, sum.sum(0, 60), "a second later");
        assertEquals(0f, sum.sum(0, 60 + 5 * 60), "after the 5-second window");
    }

    @Test
    void itKeepsWorkingAfterDaysOfPlay(){
        //regression: a float clock stops growing past 2^24 ticks (about 3 days); counted one tick at a time from about
        //190 days, the window must still move on
        RollingSum sum = new RollingSum(5, 30f, 1);
        double clock = 1e9;
        sum.add(0, 5f, clock);
        for(int i = 0; i < 60; i++) clock += 1f;
        assertEquals(5f, sum.sum(0, clock), "lost within the window");
        for(int i = 0; i < 5 * 60; i++) clock += 1f;
        assertEquals(0f, sum.sum(0, clock), "still counted after the window");
    }
}
