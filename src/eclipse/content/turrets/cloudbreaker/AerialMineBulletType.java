package eclipse.content.turrets.cloudbreaker;

import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.util.*;
import mindustry.content.*;
import mindustry.entities.*;
import mindustry.entities.bullet.*;
import mindustry.gen.*;

/**
 * Cloudbreaker's mine: thrown a short way, it brakes to a stop and floats. After {@link #armTime} it watches for
 * enemy aircraft within {@link #triggerRange}, then accelerates at the nearest one and bursts on contact (air only).
 * Unused mines fizzle out when their lifetime ends.
 */
public class AerialMineBulletType extends BasicBulletType{
    public float armTime = 45f, triggerRange = 44f, seekAccel = 0.45f, maxSpeed = 6f;
    public Color blinkColor = Color.valueOf("ff795e");
    static final Color shellColor = Color.valueOf("4d4e58"), capColor = Color.valueOf("8a8b94");

    public AerialMineBulletType(float damage){
        super(3.2f, damage);
        drag = 0.055f;
        lifetime = 60f * 20f;
        collidesGround = false;
        collidesTiles = false;
        collidesAir = true;
        hittable = false;
        absorbable = false;
        reflectable = false;
        keepVelocity = false;
        despawnHit = false;
        despawnEffect = Fx.smokePuff;
        hitEffect = Fx.flakExplosion;
        shrinkY = 0f;
    }

    @Override
    public void update(Bullet b){
        super.update(b);
        if(b.time < armTime) return;
        Unit target = Units.closestEnemy(b.team, b.x, b.y, triggerRange, Unit::isFlying);
        if(target == null) return;
        Tmp.v1.set(target).sub(b).setLength(seekAccel * Time.delta);
        b.vel.add(Tmp.v1).limit(maxSpeed);
    }

    @Override
    public void draw(Bullet b){
        boolean armed = b.time >= armTime;
        Draw.color(shellColor);
        Fill.circle(b.x, b.y, 2.6f);
        Draw.color(capColor);
        Fill.circle(b.x, b.y, 1.8f);
        Draw.color(blinkColor, armed ? 0.5f + Mathf.absin(Time.time + b.id, 6f, 0.5f) : 0.25f);
        Fill.circle(b.x, b.y, 0.9f);
        Draw.reset();
    }
}
