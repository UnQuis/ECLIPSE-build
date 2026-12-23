package eclipse.content.materials.nitrogenchemistry;

import arc.graphics.*;
import eclipse.content.materials.*;
import eclipse.content.materials.petrochemicals.*;
import eclipse.content.materials.water.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;

/** Nitrogen chemistry: ammonia, nitric acid, ammonium nitrate and ANFO. */
public class NitrogenChemistry extends MaterialFamily{
    public static Liquid ammonia, nitricAcid;
    public static Item ammoniumNitrate, anfo;

    public NitrogenChemistry(){
        text("ammonia", "Ammonia",
            "A pungent gas synthesized from nitrogen and hydrogen under high pressure. The foundation of nitrogen chemistry.", """
            Synthesized from nitrogen and hydrogen in the pressurized Pressure Reactor. The base of nitric acid, fertilizer, ammonium nitrate and acrylonitrile.
            """);
        text("nitric-acid", "Nitric Acid",
            "A strong oxidizing acid made from ammonia. Used to produce nitrates. [scarlet]Corrodes ordinary liquid blocks; use polymer conduits and tanks.[]", """
            Made from ammonia in the Pressure Reactor (twice as fast with platinum). Used for nitrates, aqua regia, fuel reprocessing and superconductors.
            [scarlet]Corrosive.[]
            """);
        text("ammonium-nitrate", "Ammonium Nitrate",
            "A powerful oxidizer. Mixed with diesel into ANFO. Highly explosive.", """
            A powerful oxidizer made from nitric acid and ammonia. The Chemical Reactor mixes it with diesel into ANFO, and the Minelayer can fire it directly as mines.
            """);
        text("anfo", "ANFO",
            "Ammonium nitrate fuel oil. A bulk blasting charge that needs a booster to detonate.", """
            Mixed from ammonium nitrate and diesel in the Chemical Reactor. Used as the bulk charge for terrain excavation; Blast Compound is the booster.
            """);
    }

    @Override
    public void create(){
        ammonia = new Liquid("ammonia", Color.valueOf("c9e6f2")){{
            gas = true;
            flammability = 0.2f;
            effect = StatusEffects.corroded;
            coolant = false;
        }};

        nitricAcid = new CorrosiveLiquid("nitric-acid", Color.valueOf("f0d98c")){{
            viscosity = 0.6f;
            effect = StatusEffects.corroded;
            coolant = false;
        }};

        ammoniumNitrate = new Item("ammonium-nitrate", Color.valueOf("f2efe4")){{
            flammability = 0.2f;
            explosiveness = 0.8f;
            cost = 1f;
        }};

        anfo = new Item("anfo", Color.valueOf("eadfbe")){{
            flammability = 0.3f;
            explosiveness = 1.2f;
            cost = 1.2f;
        }};
    }

    @Override
    public void research(Research r){
        r.after(Water.purifiedWater, ammonia);
        r.after(ammonia, nitricAcid);
        r.after(Petrochemicals.sulfur, ammoniumNitrate);
        r.after(ammoniumNitrate, anfo);
    }

    @Override
    public void menu(Menu m){
        m.after(Water.wastewater, ammonia);
        m.after(ammonia, nitricAcid);
        m.after(Items.blastCompound, ammoniumNitrate);
        m.after(ammoniumNitrate, anfo);
    }
}
