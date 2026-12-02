package eclipse.content.support.componentdepot;

import eclipse.content.machines.extruder.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;

import static eclipse.content.materials.aetherite.Aetherite.*;
import static eclipse.content.materials.aluminium.Aluminium.*;
import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.lead.Lead.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static eclipse.content.materials.tungsten.Tungsten.*;
import static mindustry.type.ItemStack.*;

public class ComponentDepotDefinition extends BlockDefinition{
    public static Block componentDepot;

    public ComponentDepotDefinition(){
        name = "Component Depot";
        description = "Stores mechanical components, parts and formed metal (plates, rods, wire, bolts...) only, so they can stay next to their production lines. Keeps your core stocked with up to 200 of each component from anywhere on the map, so you can always build with them. Never merges with the core.";
        wiki = """
            Storage for components, parts and formed metal only (gears, plates, foil, rods, wire, bolts, screws, rings, springs, motors, pumps, sensors...). Place it at the end of your component lines: it keeps your core stocked with up to 200 of each component from anywhere on the map, so you can always build, without belting everything to the core. It never merges with the core.
            """;
    }

    @Override
    public Block create(){
        return componentDepot = new ComponentDepot("component-depot"){{
            requirements(Category.effect, with(Items.titanium, 100, Items.lead, 100, copperGear, 30, titaniumGear, 10));
            size = 3;
            health = 600;
            itemCapacity = 1000;
            accepted.addAll(copperGear, titaniumRod, titaniumGear, pressureCasing, industrialBearing, superalloyFrame, precisionComponent, experimentalCore,
                copperWire, circuitBoard, controlUnit,
                //forms and parts: building costs use them too
                copperPlate, leadPlate, titaniumPlate, aluminiumPlate, superalloyPlate, tungstenPlate, copperFoil, aluminiumFoil,
                tungstenRod, aluminiumWire, magnetWire, titaniumBolt, titaniumScrew, titaniumRing, titaniumSpring, superalloyGear,
                resistor, capacitor, transistor, insulatedCable,
                electricMotor, permanentMagnetMotor, superconductingMotor, pumpUnit, piston, rotor, heatingCoil, sensor, emitter);
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Extruder.extruder;
    }

    @Override
    public Content menuAfter(){
        return Blocks.container;
    }
}
