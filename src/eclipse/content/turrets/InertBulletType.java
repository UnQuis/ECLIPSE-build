package eclipse.content.turrets;

import mindustry.content.*;
import mindustry.entities.bullet.*;

/**
 * A bullet that never collides and can't be hit, absorbed or reflected: a cloud, a fuse mark, a shockwave. It stands where
 * it was made, shows no hit, despawn, shoot or smoke effect of its own, and does its work in its own update, draw or despawn.
 */
public class InertBulletType extends BulletType{

    public InertBulletType(float damage){
        super(0f, damage);
        collides = false;
        collidesGround = false;
        collidesAir = false;
        collidesTiles = false;
        hittable = false;
        absorbable = false;
        reflectable = false;
        keepVelocity = false;
        despawnHit = false;
        hitEffect = Fx.none;
        despawnEffect = Fx.none;
        shootEffect = Fx.none;
        smokeEffect = Fx.none;
    }
}
