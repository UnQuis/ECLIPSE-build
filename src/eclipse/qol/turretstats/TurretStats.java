package eclipse.qol.turretstats;

import arc.*;
import arc.struct.*;
import arc.util.*;
import eclipse.qol.common.*;
import mindustry.core.*;
import mindustry.game.EventType.*;
import mindustry.gen.*;
import mindustry.graphics.*;
import mindustry.ui.*;
import mindustry.world.*;
import mindustry.world.blocks.defense.turrets.*;
import mindustry.world.blocks.defense.turrets.Turret.*;

import static mindustry.Vars.*;

/**
 * Combat statistics for every turret, vanilla and modded: damage per second (last {@link #window} seconds), enemies
 * killed and total damage dealt to enemy units, shown as bars in the turret's info panel.
 * <p>
 * The game reports each bullet hit (direct or splash) after the damage is applied, but not the amount. So every unit's
 * health + shield is noted at the start of each update; a hit's damage is how much that dropped since the last note.
 * Fragments, mines and lightning a turret's shots release count for that turret. Counted since the map was loaded.
 */
public class TurretStats{
    public static final int window = 5;
    static final float slotTicks = 30f;

    public static class Stats{
        public float damage;
        public int kills;
        /** Damage over the last {@link #window} seconds. */
        final RollingSum recent = new RollingSum(window, slotTicks, 1);

        void add(float amount){
            recent.add(0, amount, Time.time);
            damage += amount;
        }

        public float dps(){
            return recent.sum(0, Time.time) / window;
        }
    }

    static final ObjectMap<Building, Stats> stats = new ObjectMap<>();
    /** Each unit's health + shield, noted at the start of the update and after every hit. */
    static final IntFloatMap hp = new IntFloatMap();

    /** Call after anything else that adds damage on hits, so that damage is counted too. */
    public static void init(){
        Events.on(WorldLoadEvent.class, e -> stats.clear());
        Events.run(Trigger.update, () -> {
            hp.clear();
            if(state.isPlaying()) Groups.unit.each(u -> hp.put(u.id, life(u)));
        });
        Events.on(UnitDamageEvent.class, e -> {
            float now = life(e.unit), before = hp.get(e.unit.id, now);
            hp.put(e.unit.id, now);
            Stats s = of(e.bullet);
            if(s != null && before > now) s.add(before - now);
        });
        Events.on(UnitBulletDestroyEvent.class, e -> {
            Stats s = of(e.bullet);
            if(s != null) s.kills++;
        });
        Events.on(ClientLoadEvent.class, e -> addBars());
    }

    static float life(Unit u){
        return Math.max(u.health, 0f) + Math.max(u.shield, 0f);
    }

    static @Nullable Stats of(@Nullable Bullet b){
        if(b == null || !(b.owner instanceof TurretBuild t)) return null;
        return stats.get(t, Stats::new);
    }

    /** What a turret that hasn't hit anything shows. */
    static final Stats none = new Stats();

    /** A turret's statistics (empty if it has not hit anything yet). */
    public static Stats get(Building turret){
        return stats.get(turret, none);
    }

    /** DPS, kills and damage bars on every turret's info panel. */
    public static void addBars(){
        for(Block block : content.blocks()){
            if(!(block instanceof Turret turret)) continue;
            turret.addBar("eclipse-dps", (TurretBuild b) -> new Bar(
                () -> Core.bundle.format("bar.eclipse-turret-dps", UI.formatAmount((long)get(b).dps())), () -> Pal.remove, () -> get(b).dps() > 0f ? 1f : 0f));
            turret.addBar("eclipse-kills", (TurretBuild b) -> new Bar(
                () -> Core.bundle.format("bar.eclipse-turret-kills", get(b).kills), () -> Pal.accent, () -> 0f));
            turret.addBar("eclipse-damage", (TurretBuild b) -> new Bar(
                () -> Core.bundle.format("bar.eclipse-turret-damage", UI.formatAmount((long)get(b).damage)), () -> Pal.accent, () -> 0f));
        }
    }
}
