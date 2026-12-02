package eclipse.content.turrets.primer;

import arc.graphics.*;
import mindustry.content.*;
import mindustry.entities.bullet.*;
import mindustry.gen.*;

/** The Primer's shot: weak, and it leaves a fuse mark where it ends. */
public class PrimerBulletType extends BasicBulletType{
    public final FuseBulletType fuse;

    public PrimerBulletType(float speed, float damage, FuseBulletType fuse){
        super(speed, damage);
        this.fuse = fuse;
        despawnHit = true;
        width = 8f;
        height = 12f;
        frontColor = Color.white;
        backColor = Color.valueOf("ffb46b");
        trailColor = backColor;
        trailLength = 8;
        trailWidth = 2f;
        despawnEffect = Fx.none;
    }

    @Override
    public void hit(Bullet b, float x, float y, boolean createFrags){
        super.hit(b, x, y, createFrags);
        fuse.create(b.owner, b.team, x, y, 0f);
    }
}
