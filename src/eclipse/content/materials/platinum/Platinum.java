package eclipse.content.materials.platinum;

import arc.graphics.*;
import eclipse.content.materials.machineparts.*;
import eclipse.content.materials.molybdenum.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.environment.*;

import static eclipse.content.materials.platinum.Platinum.*;

/** Platinum: its ore (sperrylite) and the metal. */
public class Platinum extends MaterialFamily{
    public static Item sperrylite, platinum;
    public static Block orePlatinum;

    public Platinum(){
        text("sperrylite", "Sperrylite",
            "Platinum arsenide, a platinum ore found with nickel deposits. Processed into platinum.", """
            Platinum arsenide, a platinum ore found with nickel deposits. What the platinum veins drop. Three ways to get platinum out of it: crush and sort it in the Ore Crusher (1 platinum per ore), float it in the Flotation Cell with water (1.5 per ore, with nickel), or leach it in sulfuric acid and electrowin it in the Electrolyzer (2 per ore, with nickel; acidic waste).
            """);
        text("platinum", "Platinum",
            "A rare, inert precious metal. An outstanding catalyst.", """
            The rarest metal. Its ore lies very far from the core; the Platinum Refinery dissolves trace platinum out of scrap with aqua regia, and the Ore Washer finds a little.

            Platinum is a catalyst (it doubles the Pressure Reactor's speed and drives the Chemical Synthesis Complex) and goes into experimental cores and legendary modules.
            """);
        text("ore-platinum", "Platinum Ore",
            "", """
            The rarest metal ore: small veins very far from the starting core.
            """);
    }

    @Override
    public void create(){
        platinum = new Item("platinum", Color.valueOf("e4e6ea")){{
            hardness = 4;
            cost = 1.8f;
        }};

        sperrylite = new Item("sperrylite", Color.valueOf("c8ccd2")){{ hardness = platinum.hardness; cost = platinum.cost * 0.6f; }};

        orePlatinum = new OreBlock("ore-platinum", sperrylite);
        vein(orePlatinum, 16f, 0.89f, 0.84f, 0.45f);
    }

    @Override
    public void research(Research r){
        r.after(Items.tungsten, platinum);
    }

    @Override
    public void menu(Menu m){
        m.after(Molybdenum.molybdenite, sperrylite);
        m.after(MachineParts.heatingCoil, platinum);
        m.after(Molybdenum.oreMolybdenum, orePlatinum);
    }
}
