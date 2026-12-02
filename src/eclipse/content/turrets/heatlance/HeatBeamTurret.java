package eclipse.content.turrets.heatlance;

import mindustry.world.blocks.defense.turrets.*;

/**
 * A continuous beam that grows stronger with heat above its requirement, up to {@link #maxHeatEfficiency}. Vanilla's
 * continuous turrets cap beam damage at 100% efficiency, so extra heat would do nothing.
 */
public class HeatBeamTurret extends ContinuousTurret{
    public HeatBeamTurret(String name){
        super(name);
    }

    public class HeatBeamTurretBuild extends ContinuousTurretBuild{
        @Override
        protected void updateBullet(BulletEntry entry){
            super.updateBullet(entry);
            if(scaleDamageEfficiency && entry.bullet != null) entry.bullet.damage = entry.bullet.type.damage * efficiency * timeScale * entry.bullet.damageMultiplier();
        }
    }
}
