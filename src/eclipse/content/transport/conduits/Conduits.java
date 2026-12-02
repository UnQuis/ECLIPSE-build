package eclipse.content.transport.conduits;

import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.liquid.*;

import static eclipse.content.materials.EclipseItems.*;
import static eclipse.content.materials.aluminium.Aluminium.*;
import static eclipse.content.materials.chromium.Chromium.*;
import static eclipse.content.materials.glass.Glass.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static eclipse.content.materials.surgesuperalloy.SurgeSuperalloy.*;
import static mindustry.type.ItemStack.*;

/** Fast conduit tiers after the vanilla plated conduit, one per material. */
public class Conduits extends ContentFamily{
    public static Block aluminiumConduit, chromiumConduit, superalloyConduit, carbideConduit, surgeConduit;

    public Conduits(){
        text("aluminium-conduit", "Aluminium Conduit",
            "A wide-bore conduit. Carries 3600 liquid per second (plated conduit: 3000). Corrosion-resistant.", """
            A wide conduit, 3600 liquid per second, and corrosion-resistant.
            """);
        text("chromium-conduit", "Chromium Conduit",
            "Carries 4200 liquid per second. Corrosion-resistant.", """
            4200 liquid per second, corrosion-resistant.
            """);
        text("superalloy-conduit", "Superalloy Conduit",
            "Carries 4800 liquid per second. Corrosion-resistant.", """
            4800 liquid per second, corrosion-resistant.
            """);
        text("carbide-conduit", "Carbide Conduit",
            "Carries 5400 liquid per second. Corrosion-resistant.", """
            5400 liquid per second, corrosion-resistant.
            """);
        text("surge-conduit", "Surge Conduit",
            "The highest-capacity conduit. Carries 6000 liquid per second. Corrosion-resistant.", """
            The highest-capacity conduit, 6000 liquid per second, corrosion-resistant.
            """);
    }

    @Override
    public void create(){
        aluminiumConduit = conduit("aluminium-conduit", 3600f, 90, with(aluminium, 1, Items.metaglass, 1));

        chromiumConduit = conduit("chromium-conduit", 4200f, 110, with(chromium, 1, reinforcedGlass, 1));

        superalloyConduit = conduit("superalloy-conduit", 4800f, 140, with(superalloy, 1, reinforcedGlass, 1));

        carbideConduit = conduit("carbide-conduit", 5400f, 170, with(tungstenCarbide, 1, reinforcedGlass, 1));

        surgeConduit = conduit("surge-conduit", 6000f, 200, with(surgeSuperalloy, 1, reinforcedGlass, 1));
    }

    @Override
    public void research(Research r){
        r.after(Blocks.platedConduit, aluminiumConduit);
        r.after(aluminiumConduit, chromiumConduit);
        r.after(chromiumConduit, superalloyConduit);
        r.after(superalloyConduit, carbideConduit);
        r.after(carbideConduit, surgeConduit);
    }

    @Override
    public void menu(Menu m){
        m.after(Blocks.platedConduit, aluminiumConduit);
        m.after(aluminiumConduit, chromiumConduit);
        m.after(chromiumConduit, superalloyConduit);
        m.after(superalloyConduit, carbideConduit);
        m.after(carbideConduit, surgeConduit);
    }

    /** Measured: a conduit moves up to its liquid capacity every tick, so flow/s = capacity * 60. */
    static Block conduit(String name, float perSecond, int hp, ItemStack[] cost){
        return new Conduit(name){{
            requirements(Category.liquid, cost);
            health = hp;
            liquidCapacity = perSecond / 60f;
            liquidPressure = 1.025f;
        }};
    }
}
