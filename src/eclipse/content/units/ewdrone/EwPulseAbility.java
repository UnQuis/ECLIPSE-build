package eclipse.content.units.ewdrone;

import arc.*;
import arc.graphics.*;
import arc.scene.ui.layout.*;
import arc.util.*;
import eclipse.content.units.*;
import mindustry.gen.*;
import mindustry.world.blocks.defense.turrets.*;

import static mindustry.Vars.*;

/**
 * Electronic Warfare Drone pulse: every interval, enemy turrets in range are slowed
 * (aim and fire) for a while. One bounded effect: it never disables a turret,
 * never touches other buildings, units, cores or waves, and a slowed turret is not slowed further.
 */
public class EwPulseAbility extends PulseAbility{
    public float slow = 0.5f;

    public EwPulseAbility(){
        super(80f, 300f, 240f, Color.valueOf("7fd8ff"));
    }

    @Override
    protected void pulse(Unit unit){
        indexer.allBuildings(unit.x, unit.y, range, b -> {
            if(b.team != unit.team && b.block instanceof Turret) b.applySlowdown(slow, duration);
        });
    }

    @Override
    public void addStats(Table t){
        super.addStats(t);
        t.add(Core.bundle.format("ability.eclipse-ewpulse.stats", Strings.autoFixed(range / tilesize, 1), Strings.autoFixed(interval / 60f, 1),
            Math.round((1f - slow) * 100), Strings.autoFixed(duration / 60f, 1)));
    }
}
