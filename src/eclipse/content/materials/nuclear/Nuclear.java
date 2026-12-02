package eclipse.content.materials.nuclear;

import arc.graphics.*;
import eclipse.content.materials.acids.*;
import eclipse.content.materials.water.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;

/** The nuclear fuel cycle: fuel rods, heavy water, deuterium and the liquid sodium coolant. */
public class Nuclear extends MaterialFamily{
    public static Item thoriumFuelRod, spentFuelRod;
    public static Liquid heavyWater, deuterium, liquidSodium;

    public Nuclear(){
        text("thorium-fuel-rod", "Thorium Fuel Rod",
            "Thorium pellets sealed in superalloy cladding. Fuel for the fission reactor. Radioactive.", """
            Thorium sealed in superalloy cladding by the Assembler. It fuels the Fission Reactor. Each spent rod can be reprocessed with nitric acid to recover thorium, so a reactor does not need endless mining.
            """);
        text("spent-fuel-rod", "Spent Fuel Rod",
            "A depleted fuel rod. Reprocess it with nitric acid to recover thorium. Radioactive.", """
            What a fission reactor leaves behind. Do not let it pile up in the reactor: send it to the Reprocessing Plant, which recovers thorium with nitric acid (and makes acidic waste to neutralize).
            """);
        text("heavy-water", "Heavy Water",
            "Water made with deuterium, a heavier hydrogen. Concentrated by long electrolysis, then electrolysed again into deuterium.", """
            Water whose hydrogen is deuterium, about 1 part in 6400 of natural water. Light water splits faster, so long electrolysis leaves the heavy water behind: the Electrolyzer's heavy water recipe gives a trickle of it out of the front, with hydrogen and oxygen out of the sides. Electrolyse it again for deuterium.
            """);
        text("deuterium", "Deuterium",
            "Heavy hydrogen: the fuel of the Fusion Reactor. Flammable.", """
            Heavy hydrogen, electrolysed out of heavy water. The Fusion Reactor fuses it with tritium bred from lithium; the World Engine's Confinement stage needs a large supply.
            """);
        text("liquid-sodium", "Liquid Sodium",
            "Molten sodium metal. Cools the Breeder Reactor without slowing its fast neutrons. Burns in air.", """
            Sodium metal, electrolysed out of brine in the Electrolyzer (real plants use molten salt). The Breeder Reactor's coolant: it carries the heat away without slowing the fast neutrons that breed new fuel.
            """);
    }

    @Override
    public void create(){
        thoriumFuelRod = new Item("thorium-fuel-rod", Color.valueOf("c96fa0")){{
            radioactivity = 1.2f;
            explosiveness = 0.3f;
            cost = 2f;
        }};

        spentFuelRod = new Item("spent-fuel-rod", Color.valueOf("6d5a63")){{
            radioactivity = 0.8f;
            cost = 1f;
        }};

        //only electrolysed further into deuterium, so it is not offered as a coolant
        heavyWater = new Liquid("heavy-water", Color.valueOf("6fa8e8")){{
            heatCapacity = 0.45f;
            effect = StatusEffects.wet;
            coolant = false;
        }};

        //burns like hydrogen
        deuterium = new Liquid("deuterium", Color.valueOf("ffb3c8")){{
            gas = true;
            flammability = 1f;
            barColor = Color.valueOf("ff9ab6");
            coolant = false;
        }};

        //burns in air, and is kept out of turrets and modules (not a coolant for them)
        liquidSodium = new Liquid("liquid-sodium", Color.valueOf("e0e2e8")){{
            temperature = 0.6f;
            heatCapacity = 0.6f;
            viscosity = 0.4f;
            flammability = 0.6f;
            coolant = false;
        }};
    }

    @Override
    public void research(Research r){
        r.after(Items.thorium, thoriumFuelRod);
        r.after(thoriumFuelRod, spentFuelRod);
        r.after(Water.purifiedWater, heavyWater);
        r.after(heavyWater, deuterium);
        r.after(Water.brine, liquidSodium);
    }

    @Override
    public void menu(Menu m){
        m.after(Items.thorium, thoriumFuelRod);
        m.after(thoriumFuelRod, spentFuelRod);
        m.after(Water.purifiedWater, heavyWater);
        m.after(Liquids.hydrogen, deuterium);
        m.after(Acids.sodiumHydroxide, liquidSodium);
    }
}
