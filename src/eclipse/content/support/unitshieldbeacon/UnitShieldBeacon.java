package eclipse.content.support.unitshieldbeacon;

import arc.*;
import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.struct.*;
import arc.util.io.*;
import eclipse.content.support.*;
import eclipse.systems.*;
import mindustry.entities.*;
import mindustry.graphics.*;
import mindustry.ui.*;
import mindustry.world.meta.*;

import static mindustry.Vars.*;

/**
 * Unit Shield Beacon: a finite, shared shield pool for friendly units in range. Buildings get nothing.
 * It tops units up to {@link #unitCap} through {@link ShieldGrants}, and the granted part is taken back when a unit
 * leaves the field.
 * Recharging needs power and slows while the field is under pressure. Only the server changes unit shields.
 */
public class UnitShieldBeacon extends AnimatedBlock{
    public static final Stat poolStat = new Stat("eclipse-shield-pool", StatCat.function);

    public float range = 12f * tilesize;
    /** Shared pool, its recharge per second at full power, and the slowdown while shields were granted recently. */
    public float poolCapacity = 1500f, rechargePerSecond = 15f, pressureRecharge = 0.3f;
    /** Most shield the beacon tops a unit up to, and how much it grants per unit per pass. */
    public float unitCap = 80f, grantPerPass = 20f;
    public float passInterval = 15f;
    public Color fieldColor = Color.valueOf("7fd8ff");

    public UnitShieldBeacon(String name){
        super(name);
        update = true;
        solid = true;
        hasPower = true;
        sync = true;
    }

    @Override
    public void setStats(){
        super.setStats();
        stats.add(Stat.range, range / tilesize, StatUnit.blocks);
        stats.add(poolStat, Core.bundle.format("stat.eclipse-shield-pool-value", (int)poolCapacity, (int)unitCap, (int)rechargePerSecond));
    }

    @Override
    public void setBars(){
        super.setBars();
        addBar("eclipse-pool", (BeaconBuild e) -> new Bar(
            () -> Core.bundle.format("bar.eclipse-shield-pool", (int)e.pool, e.covered),
            () -> fieldColor,
            () -> e.pool / poolCapacity));
    }

    @Override
    public void drawPlace(int x, int y, int rotation, boolean valid){
        super.drawPlace(x, y, rotation, valid);
        Drawf.dashCircle(x * tilesize + offset, y * tilesize + offset, range, fieldColor);
    }

    public class BeaconBuild extends AnimatedBuild{
        public float pool, passTimer, pressure;
        public int covered;
        /** Saved, so it can still be taken back after loading. */
        final ShieldGrants granted = new ShieldGrants();
        final IntSet seen = new IntSet();

        @Override
        public void updateTile(){
            animate(efficiency > 0f);
            pressure = Math.max(0f, pressure - delta());
            float rate = rechargePerSecond * efficiency * (pressure > 0f ? pressureRecharge : 1f);
            pool = Math.min(poolCapacity, pool + rate * delta() / 60f);

            passTimer += delta();
            if(passTimer < passInterval) return;
            passTimer = 0f;
            if(net.client()) return;

            seen.clear();
            covered = 0;
            Units.nearby(team, x, y, range, u -> {
                if(u.dead) return;
                seen.add(u.id);
                covered++;
                float add = granted.topUp(u, unitCap, grantPerPass, pool);
                if(add > 0f){
                    pool -= add;
                    pressure = 120f;
                }
            });

            //units that left the field or died lose what this beacon granted
            granted.revokeExcept(seen);
        }

        @Override
        public void onRemoved(){
            //a destroyed or removed beacon takes its shields with it
            granted.revokeAll();
            super.onRemoved();
        }

        @Override
        public void drawSelect(){
            super.drawSelect();
            Drawf.dashCircle(x, y, range, fieldColor);
        }

        @Override
        public void draw(){
            super.draw();
            if(efficiency > 0f && pool > 1f){
                Draw.z(Layer.shields);
                Draw.color(fieldColor, 0.08f + 0.08f * (pool / poolCapacity));
                Fill.circle(x, y, range);
                Draw.color(fieldColor, 0.5f);
                Lines.stroke(1f);
                Lines.circle(x, y, range);
                Draw.reset();
            }
        }

        @Override
        public byte version(){
            return 2;
        }

        /** Total shield currently granted (tests). */
        public float grantedTotal(){
            return granted.total();
        }

        @Override
        public void write(Writes write){
            super.write(write);
            write.f(pool);
            granted.write(write);
        }

        @Override
        public void read(Reads read, byte revision){
            super.read(read, revision);
            if(revision >= 1) pool = read.f();
            if(revision >= 2) granted.read(read);
        }
    }

}
