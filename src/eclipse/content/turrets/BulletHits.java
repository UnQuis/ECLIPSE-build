package eclipse.content.turrets;

import arc.*;
import mindustry.game.EventType.*;
import mindustry.gen.*;

/** Damage a bullet deals outside its own collision (shockwaves, pulls, chain jumps), reported like a normal hit. */
public class BulletHits{
    /** Damages a unit as a hit by this bullet would, so turret statistics and kill credit count it. */
    public static void hurt(Bullet b, Unit u, float damage){
        u.damage(damage);
        Events.fire(new UnitDamageEvent().set(u, b));
        if(u.health <= 0f && !u.dead) Events.fire(new UnitBulletDestroyEvent(u, b));
    }
}
