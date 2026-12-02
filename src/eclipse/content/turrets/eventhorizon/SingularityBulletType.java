package eclipse.content.turrets.eventhorizon;

import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.util.*;
import eclipse.content.turrets.*;
import mindustry.content.*;
import mindustry.entities.*;
import mindustry.entities.bullet.*;
import mindustry.gen.*;
import mindustry.graphics.*;

import static mindustry.Vars.*;

/**
 * A singularity: drifts to the point it was aimed at and stops there, pulling every enemy unit (ground and air)
 * within {@link #pullRadius} toward it and hurting them, then collapses at the end of its life in a blast
 * (splash damage). Heavier units are pulled less.
 */
public class SingularityBulletType extends BulletType{
    /** Pull per tick at the centre (impulse, so heavier units move less), and damage every tickInterval ticks at the centre. */
    public float pullRadius = 72f, pullForce = 30f, tickDamage = 6f, tickInterval = 10f;
    public Color glowColor = Color.valueOf("7fe0ff");

    public SingularityBulletType(float speed, float collapseDamage){
        super(speed, 0f);
        splashDamage = collapseDamage;
        splashDamageRadius = 64f;
        lifetime = 60f * 5f;
        collides = false;
        collidesTiles = false;
        hittable = false;
        absorbable = false;
        reflectable = false;
        keepVelocity = false;
        despawnHit = true;
        hitEffect = Fx.none;
        despawnEffect = Fx.none;
        hitSound = Sounds.explosionArtilleryShockBig;
        hitShake = 6f;
        lightRadius = 60f;
        lightColor = glowColor;
        shootEffect = Fx.lancerLaserShoot;
        smokeEffect = Fx.none;
        scaledSplashDamage = true;
    }

    @Override
    protected float calculateRange(){
        return speed * lifetime * 0.5f;
    }

    @Override
    public void update(Bullet b){
        //travel to the aim point, then hold there
        if(b.vel.len() > 0.01f && (b.within(b.aimX, b.aimY, b.vel.len() * 1.5f) || b.time > lifetime * 0.5f)) b.vel.setZero();
        float grow = Mathf.clamp(b.time / 40f);
        boolean tick = b.timer(3, tickInterval);
        Units.nearbyEnemies(b.team, b.x, b.y, pullRadius * grow, u -> {
            if(!u.checkTarget(true, true)) return;
            float strength = 1f - u.dst(b) / (pullRadius + 1f);
            u.impulseNet(Tmp.v1.set(b.x - u.x, b.y - u.y).setLength(pullForce * strength * Time.delta));
            if(tick) BulletHits.hurt(b, u, tickDamage * Mathf.lerp(0.4f, 1f, strength));
        });
        if(Mathf.chanceDelta(0.4f)){
            Tmp.v1.rnd(pullRadius * grow * Mathf.random(0.6f, 1f));
            Fx.hitLaserBlast.at(b.x + Tmp.v1.x, b.y + Tmp.v1.y, 0f, glowColor);
        }
    }

    @Override
    public void despawned(Bullet b){
        super.despawned(b);
        Fx.dynamicExplosion.at(b.x, b.y, splashDamageRadius / tilesize / 2f);
        Fx.shockwave.at(b.x, b.y);
    }

    @Override
    public void draw(Bullet b){
        float grow = Mathf.clamp(b.time / 40f), r = 4f + 6f * grow;
        Draw.color(glowColor, 0.35f);
        Lines.stroke(1.5f);
        for(int i = 0; i < 3; i++) Lines.arc(b.x, b.y, r + 6f + i * 5f, 0.3f, -b.time * (4f - i) + i * 120f);
        Draw.color(glowColor);
        Fill.circle(b.x, b.y, r + 1.5f + Mathf.absin(Time.time, 3f, 1f));
        Draw.color(Color.black);
        Fill.circle(b.x, b.y, r);
        Draw.reset();
        Drawf.light(b.x, b.y, lightRadius * grow, glowColor, 0.7f);
    }
}
