package eclipse.content.transport.conveyors;

import eclipse.defs.*;
import mindustry.content.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.distribution.*;

import static eclipse.content.materials.EclipseItems.*;
import static eclipse.content.materials.aluminium.Aluminium.*;
import static eclipse.content.materials.chromium.Chromium.*;
import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.polymers.Polymers.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static eclipse.content.materials.surgesuperalloy.SurgeSuperalloy.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static mindustry.type.ItemStack.*;

/** Fast conveyor tiers after the vanilla armored conveyor, one per material. */
public class Conveyors extends ContentFamily{
    public static Block aluminiumConveyor, chromiumConveyor, superalloyConveyor, carbideConveyor, surgeConveyor;

    public Conveyors(){
        text("aluminium-conveyor", "Aluminium Conveyor",
            "A light, fast belt. Moves 20 items per second.", """
            A belt for 20 items per second, the first ECLIPSE belt.
            """);
        text("chromium-conveyor", "Chromium Conveyor",
            "A hardened belt. Moves 30 items per second.", """
            A belt for 30 items per second.
            """);
        text("superalloy-conveyor", "Superalloy Conveyor",
            "A high-speed belt. Moves 40 items per second.", """
            A belt for 40 items per second.
            """);
        text("carbide-conveyor", "Carbide Conveyor",
            "A very high-speed belt on tungsten carbide rollers. Moves 50 items per second.", """
            A belt for 50 items per second.
            """);
        text("surge-conveyor", "Surge Conveyor",
            "The fastest belt. Moves 60 items per second.\nVanilla junctions, routers and bridges are slower; feed it directly where possible.", """
            The fastest belt, 60 items per second. Vanilla junctions, routers and bridges are slower; feed it directly where you can.
            """);
    }

    @Override
    public void create(){
        aluminiumConveyor = conveyor("aluminium-conveyor", 20f, 70, with(aluminium, 1, Items.titanium, 1, copperGear, 1));

        chromiumConveyor = conveyor("chromium-conveyor", 30f, 80, with(chromium, 1, aluminium, 1, Items.titanium, 1, titaniumGear, 1));

        superalloyConveyor = conveyor("superalloy-conveyor", 40f, 95, with(superalloy, 1, aluminium, 1, titaniumGear, 1));

        carbideConveyor = conveyor("carbide-conveyor", 50f, 110, with(tungstenCarbide, 1, superalloy, 1, polyethylene, 1, industrialBearing, 1));

        surgeConveyor = conveyor("surge-conveyor", 60f, 130, with(surgeSuperalloy, 1, tungstenCarbide, 1, industrialBearing, 1));

        patchVanilla(); //the vanilla junction and bridges keep up with these belts
    }

    @Override
    public void research(Research r){
        r.after(Blocks.titaniumConveyor, aluminiumConveyor);
        r.after(aluminiumConveyor, chromiumConveyor);
        r.after(chromiumConveyor, superalloyConveyor);
        r.after(superalloyConveyor, carbideConveyor);
        r.after(carbideConveyor, surgeConveyor);
    }

    @Override
    public void menu(Menu m){
        m.after(Blocks.armoredConveyor, aluminiumConveyor);
        m.after(aluminiumConveyor, chromiumConveyor);
        m.after(chromiumConveyor, superalloyConveyor);
        m.after(superalloyConveyor, carbideConveyor);
        m.after(carbideConveyor, surgeConveyor);
    }

    /** FastConveyor makes throughput exactly proportional to speed. */
    //parameters must not share names with Block fields (requirements, health), or the initializers assign fields to themselves
    static Block conveyor(String name, float itemsPerSecond, int hp, ItemStack[] cost){
        return new FastConveyor(name){{
            requirements(Category.distribution, cost);
            health = hp;
            speed = speedFor(itemsPerSecond);
            displayedSpeed = itemsPerSecond;
        }};
    }

    /**
     * Vanilla routing blocks that would choke the fast ECLIPSE belts (up to 60 items/s) get more headroom, with the same
     * cost, size and range: the junction (was ~25/s), the bridge conveyor (~22/s) and the phase conveyor (~30/s).
     * Routers, sorters and gates already pass a full belt. Tested in LogisticsTests.vanillaOnFastBelts.
     */
    static void patchVanilla(){
        Junction junction = (Junction)Blocks.junction;
        junction.speed = 6f;
        junction.capacity = 12;

        BufferedItemBridge bridge = (BufferedItemBridge)Blocks.itemBridge;
        bridge.speed = 8f;
        bridge.bufferCapacity = 30;
        bridge.transportTime = 0.4f;
        //vanilla hands items on with a fixed 4-tick timer (30/s at most) that no setting reaches; its transport step reads
        //that timer through the building's time scale, so run just this step 4x faster: one item per tick, 60/s
        bridge.buildType = () -> bridge.new BufferedItemBridgeBuild(){
            @Override
            public void updateTransport(Building other){
                float scale = timeScale;
                timeScale = scale * 4f;
                super.updateTransport(other);
                timeScale = scale;
            }
        };

        ((ItemBridge)Blocks.phaseConveyor).transportTime = 0.8f;
    }
}
