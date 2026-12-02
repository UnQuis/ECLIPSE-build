package eclipse.content.materials.electronics;

import arc.graphics.*;
import eclipse.content.materials.copper.*;
import eclipse.content.materials.machineparts.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;

/** Semiconductors: high-purity silicon and the electronic parts and boards made from it. */
public class Electronics extends MaterialFamily{
    public static Item hotSilicon, highPuritySilicon, resistor, capacitor, transistor, sensor, emitter, microchip, circuitBoard, controlUnit;

    public Electronics(){
        text("hot-silicon", "Hot Silicon",
            "Silicon fresh from the electric arc. Cool it in a vacuum freezer before use.", """
            Silicon reduced from sand with graphite in the arc of the Electric Furnace, too hot to use. A Vacuum Freezer cools it (tier II power). The vanilla smelter's silicon is ready to use.
            """);
        text("high-purity-silicon", "High-Purity Silicon",
            "Silicon purified with hydrochloric acid and hydrogen to semiconductor grade.", """
            Silicon purified to semiconductor grade in the Silicon Refinery, using hydrochloric acid and hydrogen. Microchips are etched from it, and precision components need it too.
            """);
        text("resistor", "Resistor",
            "A small graphite resistor. Goes on circuit boards and into sensors.", """
            Graphite and copper wire, made in the Circuit Assembler (tier II). Circuit boards and sensors use them.
            """);
        text("capacitor", "Capacitor",
            "An electrolytic capacitor: aluminium foil rolled with a polyethylene separator.", """
            Aluminium foil and polyethylene, made in the Circuit Assembler (tier III). Circuit boards use them, and the Aetherite Capacitor is a bank of them.
            """);
        text("transistor", "Transistor",
            "A silicon switch. Goes on circuit boards, sensors and emitters.", """
            High-purity silicon, copper wire and polyethylene, made in the Circuit Assembler (tier III). Circuit boards, sensors and emitters use them.
            """);
        text("sensor", "Sensor",
            "A transistor, resistors and silicon behind a reinforced-glass lens.", """
            Built in the Assembler (tier III) from a transistor, resistors, high-purity silicon and reinforced glass. Precision components and emitters are built on one, and the Wave Intelligence Scanner looks through them.
            """);
        text("emitter", "Emitter",
            "A laser emitter with a platinum-coated cavity.", """
            A sensor, transistors, platinum and reinforced glass, built in the Assembler (tier IV). The Jammer and the Wave Disruption Array broadcast through them.
            """);
        text("microchip", "Microchip",
            "Integrated circuits etched into high-purity silicon. Control electronics for advanced machinery.", """
            Integrated circuits made in the Chip Fabricator from high-purity silicon, two transistors and polyethylene. Microchips are a key late-game material: control units, modules, robots and most advanced machines use them. Build several fabricators.
            """);
        text("circuit-board", "Circuit Board",
            "Copper traces on a polyethylene board. Used in control units, smart logistics and augmentation interfaces.", """
            Copper traces on polyethylene, etched in hydrochloric acid by the Circuit Assembler. The acid leaves as acidic waste, so the printer needs a neutralizer nearby. Control units, smart logistics and augmentation interfaces use boards.
            """);
        text("control-unit", "Control Unit",
            "A microchip controller with motor drive. Automates advanced drills, smart logistics, reactors and assemblers.", """
            A microchip controller with a motor drive, built from microchips, circuit boards and AlNiCo magnets. It automates advanced drills, smart logistics, reactors and assemblers.
            """);
    }

    @Override
    public void create(){
        hotSilicon = new Item("hot-silicon", Color.valueOf("c8704a")){{
            cost = 0.8f;
        }};

        highPuritySilicon = new Item("high-purity-silicon", Color.valueOf("6d7a99")){{
            cost = 1.2f;
        }};

        resistor = new Item("resistor", Color.valueOf("d8c08a")){{ cost = 0.8f; }};

        capacitor = new Item("capacitor", Color.valueOf("5a7ab0")){{ cost = 1.2f; }};

        transistor = new Item("transistor", Color.valueOf("3a3c44")){{ cost = 1.4f; }};

        sensor = new Item("sensor", Color.valueOf("6dd0f0")){{ cost = 2f; }};

        emitter = new Item("emitter", Color.valueOf("ff5a5a")){{ cost = 2.6f; }};

        microchip = new Item("microchip", Color.valueOf("3f9a5c")){{
            cost = 1.6f;
        }};

        circuitBoard = new Item("circuit-board", Color.valueOf("3f9a5c")){{ cost = 1.3f; }};

        controlUnit = new Item("control-unit", Color.valueOf("5ab8ff")){{ cost = 2.2f; }};
    }

    @Override
    public void research(Research r){
        r.after(Items.silicon, highPuritySilicon);
        r.after(highPuritySilicon, microchip);
        r.after(Copper.copperWire, circuitBoard);
        r.after(circuitBoard, controlUnit);
    }

    @Override
    public void menu(Menu m){
        m.after(Items.silicon, hotSilicon);
        m.after(hotSilicon, highPuritySilicon);
        m.after(highPuritySilicon, resistor);
        m.after(resistor, capacitor);
        m.after(capacitor, transistor);
        m.after(transistor, sensor);
        m.after(sensor, emitter);
        m.after(emitter, microchip);
        m.after(microchip, circuitBoard);
        m.after(MachineParts.precisionComponent, controlUnit);
    }
}
