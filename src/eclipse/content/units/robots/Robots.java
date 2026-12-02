package eclipse.content.units.robots;

import eclipse.content.support.robotdispatchhub.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.world.blocks.units.*;
import mindustry.world.blocks.units.UnitFactory.*;

import static eclipse.content.materials.aluminium.Aluminium.*;
import static eclipse.content.materials.cobalt.Cobalt.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.lead.Lead.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.polymers.Polymers.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static mindustry.type.ItemStack.*;

/** Specialist robots: built in the vanilla Air Factory (unit caps and research apply) and run from a Robot Dispatch Hub. */
public class Robots extends UnitLine{
    public static RobotType logisticsDrone, repairDrone, shieldDrone;

    public Robots(){
        unit("logistics-drone", "Logistics Drone",
            "Carries up to 20 of one item from a source building to a destination building, both within its hub's range. Only delivers what the destination accepts; a turret destination gets ammo. Slower than belts; meant for awkward local routes.", """
            Carries up to 20 of one item between two buildings within its hub's range, and only delivers what the destination accepts (a turret gets ammo). Slower than a belt; use it for awkward routes, like feeding a turret on a cliff. Needs a Robot Dispatch Hub.
            """);
        unit("repair-drone", "Repair Drone",
            "Flies to one assigned building and repairs it from a finite repair charge, refilled at its hub with titanium rods. Never builds.", """
            Flies to one assigned building and repairs it from a finite repair charge, refilled at its hub with titanium rods. Assign it to an important wall or turret.
            """);
        unit("shield-drone", "Shield Support Drone",
            "Escorts the largest group of friendly units near its hub and tops them up to 40 shield from a finite pool. Recharges only at its hub. Its shields vanish if it is destroyed.", """
            Escorts the largest group of friendly units near its hub and tops their shields up to 40 from a shared pool. It recharges only at the hub, and the shields it gave vanish if it is destroyed. Slow and fragile: keep it behind your army.
            """);
    }

    @Override
    public void create(){
        logisticsDrone = new RobotType("logistics-drone"){{
            role = Role.logistics;
            health = 180f;
            speed = 1.8f;
            itemCapacity = 20;
        }};

        repairDrone = new RobotType("repair-drone"){{
            role = Role.repair;
            health = 220f;
            speed = 2f;
            itemCapacity = 0;
        }};

        //slow and fragile on purpose: an escort trade-off
        shieldDrone = new RobotType("shield-drone"){{
            role = Role.shield;
            health = 260f;
            speed = 1.3f;
            itemCapacity = 0;
        }};

        UnitFactory air = (UnitFactory)Blocks.airFactory;
        air.plans.add(
            new UnitPlan(logisticsDrone, 60f * 40f, with(aluminium, 20, microchip, 5, leadAcidCell, 5, alnicoMagnet, 4)),
            new UnitPlan(repairDrone, 60f * 50f, with(aluminium, 25, microchip, 8, controlUnit, 2, titaniumRod, 10)),
            new UnitPlan(shieldDrone, 60f * 60f, with(carbonComposite, 15, microchip, 10, alnicoMagnet, 8, precisionComponent, 3))
        );
    }

    @Override
    public void research(Research r){
        r.after(RobotDispatchHub.robotHub, logisticsDrone);
        r.after(logisticsDrone, repairDrone);
        r.after(repairDrone, shieldDrone);
    }
}
