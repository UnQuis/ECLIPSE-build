package eclipse.content.units;

import arc.graphics.*;
import arc.util.*;
import eclipse.content.turrets.*;
import mindustry.gen.*;

/** An ability that pulses every {@link #interval} ticks within {@link #range}, shown as the Jammer's ring in its colour. */
public abstract class PulseAbility extends EclipseAbility{
    public float range, interval, duration;
    public Color color;
    protected float timer;

    protected PulseAbility(float range, float interval, float duration, Color color){
        this.range = range;
        this.interval = interval;
        this.duration = duration;
        this.color = color;
    }

    @Override
    public void update(Unit unit){
        timer += Time.delta;
        if(timer < interval) return;
        timer = 0f;
        pulse(unit);
        Jammer.pulse.at(unit.x, unit.y, range, color);
    }

    /** What one pulse does. */
    protected abstract void pulse(Unit unit);
}
