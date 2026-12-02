package eclipse.content.turrets.stardustlauncher;

import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.math.*;
import eclipse.content.turrets.*;
import mindustry.gen.*;
import mindustry.graphics.*;
import mindustry.type.*;

/** A drifting cloud of one item's dust; inert on its own, fuel for the Primer's blast. */
public class StardustBulletType extends InertBulletType{
    /** How long a stardust cloud lasts, in ticks. */
    public static final float cloudLife = 60f * 4f;

    /** The sparkle's layout, the same every frame (the game's own generator is left alone). */
    static final Rand sparkle = new Rand();

    public final Item item;

    public StardustBulletType(Item item){
        super(0f);
        this.item = item;
        lifetime = cloudLife;
        layer = Layer.bullet - 2f;
    }

    @Override
    public void draw(Bullet b){
        float alpha = Math.min(b.time / 12f, 1f) * Mathf.clamp(b.fout() * 3f);
        sparkle.setSeed(b.id);
        for(int i = 0; i < 9; i++){
            float ang = sparkle.random(360f) + b.time * sparkle.range(0.6f), len = sparkle.random(2f, 9f);
            float size = sparkle.random(1f, 2.4f) * (0.7f + 0.3f * Mathf.absin(b.time + i * 9f, 5f, 1f));
            Draw.color(item.color, Color.white, sparkle.random(0.5f));
            Draw.alpha(alpha * 0.9f);
            Fill.circle(b.x + Angles.trnsx(ang, len), b.y + Angles.trnsy(ang, len), size);
        }
        Draw.color(item.color);
        Draw.alpha(alpha * 0.18f);
        Fill.circle(b.x, b.y, 10f);
        Draw.reset();
    }
}
