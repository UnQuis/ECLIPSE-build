package eclipse.content.turrets.apiary;

import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.util.*;
import mindustry.content.*;
import mindustry.entities.*;
import mindustry.entities.bullet.*;
import mindustry.gen.*;

/**
 * A drone: flies to the turret's target, then circles over it for its lifetime, firing {@link #bolt} at the nearest
 * enemy (ground or air) within {@link #fireRange} every {@link #fireInterval} ticks. It cannot be shot down or hit
 * anything itself. When its target dies it moves on to the nearest enemy within {@link #seekRange}.
 */
public class DroneBulletType extends BulletType{
    public BulletType bolt;
    public float fireInterval = 30f, fireRange = 90f, seekRange = 160f, orbitRadius = 22f, seekAccel = 0.25f, maxSpeed = 3.2f;
    public Color tint = Color.valueOf("f8c166");
    static final Color hullColor = Color.valueOf("4d4e58"), plateColor = Color.valueOf("8a8b94"), rotorColor = Color.valueOf("c8ccd8");

    public DroneBulletType(BulletType bolt){
        super(3f, 0f);
        this.bolt = bolt;
        lifetime = 60f * 10f;
        collides = false;
        collidesAir = false;
        collidesGround = false;
        collidesTiles = false;
        hittable = false;
        absorbable = false;
        reflectable = false;
        keepVelocity = false;
        despawnEffect = Fx.smokePuff;
        hitEffect = Fx.none;
        shootEffect = Fx.shootSmall;
        drag = 0f;
    }

    @Override
    protected float calculateRange(){
        return seekRange;
    }

    @Override
    public void update(Bullet b){
        Teamc target = b.data instanceof Teamc t && (!(t instanceof Healthc h) || h.isValid()) ? t : null;
        if(target == null || (b.timer(1, 20f) && !target.within(b, seekRange))){
            target = Units.closestTarget(b.team, b.x, b.y, seekRange, u -> u.checkTarget(true, true));
            b.data = target;
        }
        //circle the target (or hang around where it was)
        float cx = target == null ? b.aimX : target.getX(), cy = target == null ? b.aimY : target.getY();
        float ang = b.time * 2.5f + b.id * 47f;
        Tmp.v1.set(cx + Angles.trnsx(ang, orbitRadius) - b.x, cy + Angles.trnsy(ang, orbitRadius) - b.y);
        b.vel.add(Tmp.v1.limit(1f).scl(seekAccel * Time.delta)).limit(maxSpeed);
        b.vel.scl(1f - 0.02f * Time.delta);

        if(b.timer(2, fireInterval)){
            Unit shot = Units.closestEnemy(b.team, b.x, b.y, fireRange, u -> u.checkTarget(true, true));
            if(shot != null) bolt.create(b.owner, b.team, b.x, b.y, b.angleTo(shot));
        }
    }

    @Override
    public void draw(Bullet b){
        float rot = b.vel.angle() - 90f;
        Draw.color(hullColor);
        Fill.poly(b.x, b.y, 4, 4.5f, rot + 45f);
        Draw.color(plateColor);
        Fill.poly(b.x, b.y, 4, 3f, rot + 45f);
        Draw.color(rotorColor, 0.45f);
        for(int i = 0; i < 4; i++){
            Tmp.v1.trns(rot + 45f + i * 90f, 4.5f);
            Fill.circle(b.x + Tmp.v1.x, b.y + Tmp.v1.y, 2f + Mathf.absin(Time.time + i * 3f, 1f, 0.5f));
        }
        Draw.color(Tmp.c1.set(b.team.color).lerp(tint, 0.4f));
        Fill.circle(b.x, b.y, 1.3f);
        Draw.reset();
    }
}
