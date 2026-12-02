package eclipse.content.transport.polymerliquidblocks;

import eclipse.content.machines.steamcracker.*;
import eclipse.content.transport.conduits.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.liquid.*;

import static eclipse.content.materials.polymers.Polymers.*;
import static mindustry.type.ItemStack.*;

/** Polymer liquid blocks: conduit, router, bridge and tank that acids cannot corrode. */
public class PolymerLiquidBlocks extends ContentFamily{
    public static Block polymerConduit, polymerLiquidRouter, polymerBridgeConduit, polymerLiquidTank;

    public PolymerLiquidBlocks(){
        text("polymer-conduit", "Polymer Conduit",
            "A polyethylene-lined conduit. Immune to corrosive chemicals that eat through ordinary conduits.", """
            The first corrosion-proof conduit. Use it for acids, chlorine, sodium hydroxide and acidic waste.
            """);
        text("polymer-liquid-router", "Polymer Liquid Router",
            "A corrosion-resistant liquid router.", """
            A liquid router that corrosive liquids cannot destroy.
            """);
        text("polymer-bridge-conduit", "Polymer Bridge Conduit",
            "A corrosion-resistant bridge conduit.", """
            A bridge conduit that corrosive liquids cannot destroy.
            """);
        text("polymer-liquid-tank", "Polymer Liquid Tank",
            "A large corrosion-resistant tank. Safely stores acids, chlorine and chemical waste.", """
            A large tank that safely stores acids, chlorine and chemical waste. Useful as a buffer in front of neutralizers.
            """);
    }

    @Override
    public void create(){
        polymerConduit = new Conduit("polymer-conduit"){{
            requirements(Category.liquid, with(polyethylene, 1, Items.metaglass, 1));
            health = 90;
            liquidCapacity = 16f;
            liquidPressure = 1.025f;
        }};

        polymerLiquidRouter = new LiquidRouter("polymer-liquid-router"){{
            requirements(Category.liquid, with(polyethylene, 4, Items.metaglass, 2));
            health = 90;
            liquidCapacity = 30f;
            solid = false;
            underBullets = true;
        }};

        polymerBridgeConduit = new LiquidBridge("polymer-bridge-conduit"){{
            requirements(Category.liquid, with(polyethylene, 6, Items.metaglass, 8));
            health = 90;
            range = 4;
            liquidCapacity = 16f;
            fadeIn = moveArrows = false;
            arrowSpacing = 6f;
            ((Conduit)polymerConduit).bridgeReplacement = this;
        }};

        polymerLiquidTank = new LiquidRouter("polymer-liquid-tank"){{
            requirements(Category.liquid, with(polyethylene, 40, Items.titanium, 25, Items.metaglass, 40));
            size = 3;
            health = 700;
            liquidCapacity = 1800f;
            solid = true;
        }};
    }

    @Override
    public void research(Research r){
        r.after(SteamCracker.steamCracker, polymerConduit);
        r.after(polymerConduit, polymerLiquidRouter);
        r.after(polymerConduit, polymerBridgeConduit);
        r.after(polymerConduit, polymerLiquidTank);
    }

    @Override
    public void menu(Menu m){
        m.after(Conduits.surgeConduit, polymerConduit);
        m.after(Blocks.liquidRouter, polymerLiquidRouter);
        m.after(Blocks.bridgeConduit, polymerBridgeConduit);
        m.after(Blocks.liquidTank, polymerLiquidTank);
    }
}
