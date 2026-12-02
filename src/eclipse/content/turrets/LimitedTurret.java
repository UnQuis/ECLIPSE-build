package eclipse.content.turrets;

import arc.util.*;
import mindustry.entities.bullet.*;
import mindustry.gen.*;
import mindustry.world.blocks.defense.turrets.*;
import mindustry.world.meta.*;

/**
 * An item turret that keeps at most {@link #maxActive} of its shots alive at once, for slow, lasting shots such as the
 * Apiary's drones and the Cloudbreaker's aerial mines. Its shots are the bullets it owns of one of its ammo types, so
 * whatever they fire in turn (drone bolts, mine fragments) is not counted.
 */
public class LimitedTurret extends ItemTurret{
    public int maxActive = 6;
    /** Shown with {@link #maxActive} in the stats, if set. */
    public @Nullable Stat activeStat;

    public LimitedTurret(String name){
        super(name);
    }

    @Override
    public void setStats(){
        super.setStats();
        if(activeStat != null) stats.add(activeStat, maxActive);
    }

    public class LimitedTurretBuild extends ItemTurretBuild{
        int active;
        float countTimer;

        /** This turret's shots still alive; recounted a few times a second while it shoots. */
        public int activeShots(){
            return Groups.bullet.count(b -> b.owner == this && ammoTypes.containsValue(b.type, true));
        }

        @Override
        protected void updateShooting(){
            if((countTimer -= Time.delta) <= 0f){
                countTimer = 10f;
                active = activeShots();
            }
            if(active >= maxActive) return;
            super.updateShooting();
        }

        @Override
        protected void shoot(BulletType type){
            super.shoot(type);
            active += shoot.shots;
        }
    }
}
