package eclipse.content.units.ewdrone;

import eclipse.content.turrets.jammer.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;
import mindustry.world.blocks.units.*;
import mindustry.world.blocks.units.UnitFactory.*;

import static eclipse.content.materials.cobalt.Cobalt.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.polymers.Polymers.*;
import static eclipse.content.units.UnitParts.*;
import static mindustry.type.ItemStack.*;

/** The Electronic Warfare Drone: built in the Air Factory; its pulse slows enemy turrets for a while (see {@link EwPulseAbility}). */
public class EwDrone extends UnitLine{
    public static UnitType ewDrone;

    public EwDrone(){
        unit("ew-drone", "Electronic Warfare Drone",
            "Unarmed and fragile. Every 5 seconds it scrambles enemy turrets within 10 blocks: they aim and fire at half speed for 4 seconds. It never disables them or touches other buildings. Built in the Air Factory.", """
            Unarmed and fragile. Every 5 seconds it scrambles enemy turrets within 10 blocks so they aim and fire at half speed for 4 seconds. Send it in with an attack to blunt the enemy's defenses.
            """);
    }

    @Override
    public void create(){
        ewDrone = flyer("ew-drone", t -> {
            t.health = 300f;
            t.speed = 2.6f;
            t.armor = 2f;
            t.hitSize = 9f;
            t.accel = 0.1f;
            t.drag = 0.04f;
            t.abilities.add(new EwPulseAbility());
        });

        ((UnitFactory)Blocks.airFactory).plans.add(new UnitPlan(ewDrone, 60f * 45f, with(microchip, 15, controlUnit, 3, alnicoMagnet, 8, carbonComposite, 10)));
    }

    @Override
    public void research(Research r){
        r.after(JammerDefinition.jammer, ewDrone);
    }
}
