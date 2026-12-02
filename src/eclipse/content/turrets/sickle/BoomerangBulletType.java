package eclipse.content.turrets.sickle;

import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.util.*;
import mindustry.content.*;
import mindustry.entities.bullet.*;
import mindustry.gen.*;
import mindustry.graphics.*;

/**
 * A spinning sawblade: flies out to {@link #turnAt} of its lifetime, then curves back to the turret that threw it and
 * is caught there. It cuts through every ground unit on its path, both ways (each unit once per pass).
 */
public class BoomerangBulletType extends BasicBulletType{
    public float turnAt = 0.45f, returnAccel = 0.55f, radius = 5f;
    public Color bladeColor = Color.valueOf("c8ccd8"), edgeColor = Color.valueOf("7a7c88");

    public BoomerangBulletType(float speed, float damage){
        super(speed, damage);
        pierce = true;
        pierceBuilding = false;
        collidesAir = false;
        collidesTiles = false;
        hittable = false;
        reflectable = false;
        absorbable = false;
        keepVelocity = false;
        despawnEffect = Fx.none;
        hitEffect = Fx.hitBulletSmall;
        hitSize = 9f;
        shrinkY = 0f;
    }

    @Override
    public void update(Bullet b){
        super.update(b);
        if(b.time < b.lifetime * turnAt) return;
        //the turn: forget who was cut on the way out, so the way back cuts them again
        if(b.data != Boolean.TRUE){
            b.data = Boolean.TRUE;
            b.collided.clear();
        }
        if(!(b.owner instanceof Building home) || !home.isValid()) return;
        float speed = b.vel.len();
        Tmp.v1.set(home.x - b.x, home.y - b.y);
        if(Tmp.v1.len() < Math.max(speed, 6f)){
            b.remove();
            return;
        }
        //steer home; never slower than it was thrown, and never runs out of life on the way
        b.vel.add(Tmp.v1.setLength(returnAccel * Time.delta)).limit(this.speed * 1.2f);
        if(b.vel.len() < this.speed * 0.6f) b.vel.setLength(this.speed * 0.6f);
        b.time = Math.min(b.time, b.lifetime - 2f);
    }

    @Override
    public void draw(Bullet b){
        float rot = b.time * 18f;
        Draw.color(edgeColor);
        for(int i = 0; i < 6; i++) Drawf.tri(b.x, b.y, 3.5f, radius + 3f, rot + i * 60f);
        Draw.color(bladeColor);
        Fill.circle(b.x, b.y, radius);
        Draw.color(edgeColor);
        Fill.circle(b.x, b.y, radius * 0.35f);
        Draw.reset();
    }
}
