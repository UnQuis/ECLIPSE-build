package eclipse.content.turrets.rivet;

import arc.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.util.*;
import arc.util.io.*;
import mindustry.graphics.*;
import mindustry.world.blocks.defense.turrets.*;
import mindustry.world.meta.*;

/**
 * An item turret that spins up: while it keeps firing, its fire rate climbs to {@link #maxSpeedup} times the base
 * over {@link #spinUpTime} ticks; with nothing to shoot it winds down again over {@link #spinDownTime}.
 */
public class SpinTurret extends ItemTurret{
    public static final Stat spinStat = new Stat("eclipse-spin");

    public float maxSpeedup = 3f, spinUpTime = 180f, spinDownTime = 120f;

    public SpinTurret(String name){
        super(name);
    }

    @Override
    public void setStats(){
        super.setStats();
        stats.add(spinStat, Core.bundle.format("stat.eclipse-spin-value", Strings.autoFixed(maxSpeedup, 1), Strings.autoFixed(spinUpTime / 60f, 1)));
    }

    public class SpinTurretBuild extends ItemTurretBuild{
        /** 0 = idle, 1 = full speed. */
        public float spin;

        @Override
        public void updateTile(){
            boolean firing = isShooting() && hasAmmo() && efficiency > 0f;
            spin = firing ? Math.min(spin + delta() / spinUpTime, 1f) : Math.max(spin - delta() / spinDownTime, 0f);
            super.updateTile();
        }

        @Override
        protected float baseReloadSpeed(){
            return super.baseReloadSpeed() * (1f + spin * (maxSpeedup - 1f));
        }

        @Override
        public void draw(){
            super.draw();
            if(spin > 0.05f){
                Tmp.v1.trns(rotation, shootY - 2f - curRecoil);
                Draw.z(Layer.turret + 0.1f);
                Draw.color(Pal.turretHeat, spin * 0.6f);
                Lines.stroke(1.2f);
                Lines.circle(x + recoilOffset.x + Tmp.v1.x, y + recoilOffset.y + Tmp.v1.y, 1.5f + spin * 1.5f + Mathf.absin(Time.time, 1.5f, 0.6f));
                Draw.reset();
            }
        }

        @Override
        public void write(Writes write){
            super.write(write);
            write.f(spin);
        }

        @Override
        public void read(Reads read, byte revision){
            super.read(read, revision);
            if(revision >= 3) spin = read.f();
        }

        @Override
        public byte version(){
            return 3;
        }
    }
}
