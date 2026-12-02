package eclipse.content.units;

import arc.*;
import arc.scene.ui.layout.*;
import arc.util.*;
import eclipse.content.turrets.*;
import eclipse.setup.*;
import mindustry.content.*;
import mindustry.entities.*;
import mindustry.gen.*;

import static mindustry.Vars.*;

/**
 * The Jammer's pulse carried by a unit (Leviathan): every interval, enemy units in range are Jammed
 * (weapons 40% slower); bosses for half as long. Refreshes, never stacks; never affects buildings.
 */
public class JamPulseAbility extends PulseAbility{
    public JamPulseAbility(){
        super(140f, 180f, 240f, EclipsePal.jamming);
    }

    @Override
    protected void pulse(Unit unit){
        Units.nearbyEnemies(unit.team, unit.x, unit.y, range, u -> u.apply(Munitions.jammed, u.hasEffect(StatusEffects.boss) ? duration / 2f : duration));
    }

    @Override
    public void addStats(Table t){
        super.addStats(t);
        t.add(Core.bundle.format("ability.eclipse-jampulse.stats", Strings.autoFixed(range / tilesize, 1), Strings.autoFixed(interval / 60f, 1), Strings.autoFixed(duration / 60f, 1)));
    }
}
