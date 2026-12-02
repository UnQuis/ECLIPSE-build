package eclipse.content.turrets.thunderhead;

import arc.graphics.*;
import arc.struct.*;
import eclipse.content.turrets.*;
import eclipse.setup.*;
import mindustry.content.*;
import mindustry.entities.*;
import mindustry.entities.bullet.*;
import mindustry.gen.*;

/**
 * Thunderhead's discharge: hits one aircraft, then jumps to the nearest aircraft not hit yet (up to {@link #chains}
 * times within {@link #chainRange}), each jump dealing {@link #falloff} of the previous. Each hit applies {@link #status}.
 * Jump hits are reported like normal hits, so turret statistics count them.
 */
public class ChainBulletType extends BasicBulletType{
    public int chains = 4;
    public float chainRange = 64f, falloff = 0.75f;
    public Color chainColor = EclipsePal.electric;

    public ChainBulletType(float speed, float damage){
        super(speed, damage);
        collidesGround = false;
        collidesTiles = false;
    }

    @Override
    public void hitEntity(Bullet b, Hitboxc entity, float health){
        super.hitEntity(b, entity, health);
        if(!(entity instanceof Unit first)) return;
        IntSet hit = new IntSet();
        hit.add(first.id);
        Unit from = first;
        float damage = b.damage;
        for(int i = 0; i < chains; i++){
            damage *= falloff;
            Unit next = Units.closestEnemy(b.team, from.x, from.y, chainRange, u -> u.isFlying() && !u.dead && !hit.contains(u.id));
            if(next == null) break;
            hit.add(next.id);
            Fx.chainLightning.at(from.x, from.y, 0f, chainColor, next);
            BulletHits.hurt(b, next, damage);
            if(status != StatusEffects.none) next.apply(status, statusDuration);
            from = next;
        }
    }
}
