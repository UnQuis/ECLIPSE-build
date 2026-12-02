package eclipse.content.turrets;

import arc.graphics.*;
import mindustry.content.*;
import mindustry.entities.bullet.*;
import mindustry.gen.*;
import mindustry.graphics.*;

import static mindustry.type.ItemStack.*;

/** The bullets of the ECLIPSE turrets that need more than a stock bullet type with new numbers. */
public class TurretBullets{
    /**
     * Blast compound ammo marks what it hits with vanilla's Blasted, as vanilla's own blast ammo does.
     * A shell that only drops a mine (no damage of its own) puts it on the mine, which does the damage.
     */
    public static BulletType blasted(BulletType b){
        BulletType hits = b.fragBullet != null && b.damage <= 0f && b.splashDamage <= 0f ? b.fragBullet : b;
        hits.status = StatusEffects.blasted;
        return b;
    }

    /**
     * A mine: waits on the ground (up to 30 s) and goes off under the first ground unit; flying units pass over.
     * speed > 0 scatters it a little before it settles (dropped from a bomber).
     */
    public static MineBulletType mine(float splash, float radius, float speed){
        return new MineBulletType(speed, 0f, "eclipse-mine"){{
            drag = speed > 0f ? 0.08f : 0f;
            width = height = 10f;
            shrinkY = 0f;
            lifetime = 60f * 30f;
            collidesAir = false;
            collidesTiles = false;
            hittable = false;
            reflectable = false;
            absorbable = false;
            keepVelocity = false;
            hitSize = 6f;
            splashDamage = splash;
            splashDamageRadius = radius;
            despawnHit = false;
            despawnEffect = Fx.none;
            hitEffect = Fx.blastExplosion;
            hitSound = Sounds.explosion;
            frontColor = Color.white;
            backColor = Color.white;
            layer = Layer.debris + 0.1f;
        }};
    }

}
