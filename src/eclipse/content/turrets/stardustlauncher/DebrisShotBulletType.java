package eclipse.content.turrets.stardustlauncher;

import arc.graphics.*;
import mindustry.content.*;
import mindustry.entities.bullet.*;
import mindustry.gen.*;
import mindustry.type.*;

/** A weak shot that leaves a stardust cloud of its item wherever it ends: on a hit, or when it runs out. */
public class DebrisShotBulletType extends BasicBulletType{
    public final StardustBulletType cloud;

    public DebrisShotBulletType(Item item, float damage){
        super(3.4f, damage);
        cloud = new StardustBulletType(item);
        lifetime = 70f;
        width = 7f;
        height = 9f;
        despawnHit = true;
        frontColor = item.color.cpy().lerp(Color.white, 0.4f);
        backColor = item.color;
        hitColor = item.color;
        trailColor = item.color;
        trailLength = 5;
        trailWidth = 1.6f;
        hitEffect = Fx.hitBulletSmall;
        despawnEffect = Fx.none;
    }

    @Override
    public void hit(Bullet b, float x, float y, boolean createFrags){
        super.hit(b, x, y, createFrags);
        cloud.create(b.owner, b.team, x, y, 0f);
    }
}
