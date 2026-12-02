package eclipse.content.turrets.tremor;

import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.struct.*;
import arc.util.*;
import eclipse.content.turrets.*;
import mindustry.content.*;
import mindustry.entities.*;
import mindustry.gen.*;

/**
 * A ground shockwave from the turret's centre: a ring that grows to {@link #radius} over the bullet's lifetime and
 * hits every enemy ground unit it passes once, pushing it away from the turret and slowing it. Aircraft, buildings
 * and bullets are unaffected.
 */
public class ShockwaveBulletType extends InertBulletType{
    /** impulse: a dagger is thrown about two tiles, heavier units less. */
    public float radius = 120f, impulse = 1200f, ringWidth = 10f;
    public Color waveColor = Color.valueOf("d9b88a");

    public ShockwaveBulletType(float damage){
        super(damage);
        lifetime = 40f;
        status = StatusEffects.slow;
        statusDuration = 120f;
    }

    @Override
    protected float calculateRange(){
        return radius;
    }

    @Override
    public void init(Bullet b){
        super.init(b);
        b.data = new IntSet();
    }

    @Override
    public void update(Bullet b){
        if(!(b.data instanceof IntSet hit)) return;
        float r = radius * b.fin();
        Units.nearbyEnemies(b.team, b.x, b.y, r, u -> {
            if(u.isFlying() || !u.checkTarget(false, true) || hit.contains(u.id) || u.dst(b) < r - ringWidth - u.hitSize / 2f) return;
            hit.add(u.id);
            BulletHits.hurt(b, u, b.damage);
            u.apply(status, statusDuration);
            u.impulseNet(Tmp.v1.set(u.x - b.x, u.y - b.y).setLength(impulse));
            Fx.hitBulletSmall.at(u.x, u.y, 0f, waveColor);
        });
    }

    @Override
    public void draw(Bullet b){
        float r = radius * b.fin();
        Draw.color(waveColor, 0.75f * b.fout());
        Lines.stroke(3.5f * b.fout() + 0.5f);
        Lines.circle(b.x, b.y, r);
        Draw.color(waveColor, 0.25f * b.fout());
        Lines.stroke(ringWidth * b.fout());
        Lines.circle(b.x, b.y, Math.max(r - ringWidth / 2f, 0f));
        Draw.reset();
    }
}
