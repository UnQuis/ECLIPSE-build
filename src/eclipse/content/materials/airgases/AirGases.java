package eclipse.content.materials.airgases;

import arc.graphics.*;
import eclipse.content.materials.water.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;

/** Air separation: oxygen, argon and liquid nitrogen. */
public class AirGases extends MaterialFamily{
    public static Liquid oxygen, argon, liquidNitrogen;

    public AirGases(){
        text("oxygen", "Oxygen",
            "An oxidizing gas produced by electrolysis. Used in fuel cells and sulfuric acid production.", """
            Produced by electrolysis and air separation. Fuel cells, sulfuric acid and acrylonitrile need it.
            """);
        text("argon", "Argon",
            "An inert gas, about 1% of air. Shields electric arcs.", """
            About 1% of air, out of the front of the Air Separation Unit. The Electric Furnace runs its surge superalloy arc under argon, as real arc melting is done under an inert gas.
            """);
        text("liquid-nitrogen", "Liquid Nitrogen",
            "Nitrogen condensed to a liquid. The most effective turret coolant, colder than cryofluid. Freezes units.", """
            Nitrogen condensed in the Cryogenic Condenser. The best turret coolant (colder than cryofluid), it freezes units it hits, and the Chemical Synthesis Complex needs it for cooling.
            """);
    }

    @Override
    public void create(){
        oxygen = new Liquid("oxygen", Color.valueOf("d8efff")){{
            gas = true;
            barColor = Color.valueOf("a9d8ff");
            coolant = false;
        }};

        argon = new Liquid("argon", Color.valueOf("c9d6ff")){{
            gas = true;
        }};

        //colder and with more heat capacity than cryofluid: the best turret coolant
        liquidNitrogen = new Liquid("liquid-nitrogen", Color.valueOf("bfe3ff")){{
            temperature = 0.05f;
            heatCapacity = 1.1f;
            effect = StatusEffects.freezing;
            lightColor = Color.valueOf("bfe3ff").a(0.3f);
            coolant = true;
        }};
    }

    @Override
    public void research(Research r){
        r.after(Water.purifiedWater, oxygen);
        r.after(Liquids.cryofluid, liquidNitrogen);
    }

    @Override
    public void menu(Menu m){
        m.after(Liquids.cryofluid, oxygen);
        m.after(oxygen, argon);
        m.after(argon, liquidNitrogen);
    }
}
