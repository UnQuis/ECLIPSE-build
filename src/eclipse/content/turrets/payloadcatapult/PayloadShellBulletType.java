package eclipse.content.turrets.payloadcatapult;

import arc.graphics.g2d.*;
import mindustry.content.*;
import mindustry.entities.bullet.*;
import mindustry.gen.*;
import mindustry.graphics.*;
import mindustry.world.*;
import mindustry.world.blocks.payloads.*;

import static mindustry.Vars.*;

/** The thrown block: it tumbles along a high arc and, where it lands, explodes as that block does when destroyed. */
public class PayloadShellBulletType extends ArtilleryBulletType{

    public PayloadShellBulletType(float speed, float impactDamage){
        super(speed, 0f);
        splashDamage = impactDamage;
        splashDamageRadius = 24f;
        hitEffect = Fx.none;
        despawnEffect = Fx.none;
    }

    @Override
    public void draw(Bullet b){
        if(!(b.data instanceof BuildPayload p)){
            super.draw(b);
            return;
        }
        //bigger at the top of the arc, as if closer to the camera; it tumbles as it flies
        float scale = 1f + b.fslope() * 0.7f, s = p.block().size * tilesize * scale;
        Draw.z(Layer.bullet);
        Draw.color(0f, 0f, 0f, 0.3f);
        Draw.rect(p.icon(), b.x - 6f * b.fslope(), b.y - 6f * b.fslope(), s * 0.9f, s * 0.9f, b.time * 3f);
        Draw.color();
        Draw.rect(p.icon(), b.x, b.y, s, s, b.time * 3f);
    }

    @Override
    public void despawned(Bullet b){
        super.despawned(b);
        if(!(b.data instanceof BuildPayload p)) return;
        b.data = null;
        Tile tile = world.tileWorld(b.x, b.y);
        if(tile == null) return;
        //the game's own building explosion, from what this block holds: items, liquids and stored power
        Building build = p.build;
        build.tile = tile;
        build.set(b.x, b.y);
        build.team = b.team;
        build.onDestroyed();
    }
}
