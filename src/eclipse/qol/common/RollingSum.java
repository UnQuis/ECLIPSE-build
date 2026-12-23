package eclipse.qol.common;

/**
 * Sums over a rolling window of time, kept in slots (5 s as ten half-second slots, say): what passed a Flow Meter, the
 * damage a turret dealt. Columns are separate sums over the same window (one per item type). The caller gives the time
 * in ticks (its own clock, or the game's), as a double so a clock running for days still advances. Slots that went by
 * are cleared when the sum is next touched, so nothing has to run every tick.
 */
public class RollingSum{
    public final int columns;
    final float slotTicks;
    final float[][] slots;
    long lastSlot = -1;

    public RollingSum(float seconds, float slotTicks, int columns){
        this.slotTicks = slotTicks;
        this.columns = columns;
        slots = new float[Math.round(seconds * 60f / slotTicks)][columns];
    }

    public void add(int column, float amount, double time){
        advance(time);
        slots[(int)(lastSlot % slots.length)][column] += amount;
    }

    /** The sum of a column over the window. */
    public float sum(int column, double time){
        advance(time);
        float sum = 0f;
        for(float[] slot : slots) sum += slot[column];
        return sum;
    }

    /** Ticks the slots cover at this time: the full ones, and the part of the current one gone by. */
    public float span(double time){
        advance(time);
        return (slots.length - 1) * slotTicks + (float)(time - lastSlot * (double)slotTicks);
    }

    /** Clears the slots that went by since the last call. */
    void advance(double time){
        long now = (long)(time / slotTicks);
        if(lastSlot < 0) lastSlot = now;
        for(long s = lastSlot + 1; s <= now && s <= lastSlot + slots.length; s++) java.util.Arrays.fill(slots[(int)(s % slots.length)], 0f);
        lastSlot = Math.max(lastSlot, now);
    }
}
