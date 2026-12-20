package eclipse.qol.production;

import arc.func.*;
import arc.struct.*;
import arc.util.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.heat.*;
import mindustry.world.blocks.power.*;
import mindustry.world.blocks.production.*;
import mindustry.world.consumers.*;

/**
 * What one machine takes and makes with one recipe, read from a fixed crafter's consumers and outputs, or given by a
 * machine that can be set to several jobs ({@link Jobs}). The production numbers ({@link Rates}), the recipe chains
 * ({@link RecipeTree}) and ECLIPSE's Codex all read it from here. Content doesn't change once loaded, so each is read once.
 */
public class MachineIO{
    static final ObjectMap<Block, MachineIO> cache = new ObjectMap<>();
    static final ObjectMap<Block, Seq<MachineIO>> jobsCache = new ObjectMap<>();

    /** A block that can be set to one of several jobs (ECLIPSE's universal machines): it lists them itself. */
    public interface Jobs{
        /** One job per recipe, each with its {@link #recipe} set. */
        Seq<MachineIO> jobs();

        /** Whether any of its jobs needs heat from adjacent heaters. */
        default boolean needsHeat(){
            return false;
        }

        /** The job a newly placed one starts with, or null if it starts with none. */
        default @Nullable MachineIO placing(){
            return null;
        }
    }

    /** A building of a {@link Jobs} block: the job it is set to. */
    public interface Working{
        /** The job it is set to, or null when none is chosen. */
        @Nullable MachineIO job();

        /** Speed on top of its efficiency and time scale (an overclock); 1 for none. */
        default float boost(){
            return 1f;
        }
    }

    /** A fixed crafter that adds what its consumers don't show to its job (a catalyst). */
    public interface Extra{
        void addTo(MachineIO io);
    }

    public Block block;
    /** What a {@link Jobs} block is set to for this job (the mod's recipe object); null for a fixed crafter. */
    public @Nullable Object recipe;
    public final Seq<ItemStack> in = new Seq<>(), out = new Seq<>();
    /** Liquids per tick. */
    public final Seq<LiquidStack> liqIn = new Seq<>(), liqOut = new Seq<>();
    /** Fixed sides of the liquid outputs, in output order (relative to the block's rotation); empty: any side. */
    public int[] sides = new int[0];
    /** Seconds per craft at base speed, heat needed, and power per tick. */
    public float seconds, heat, powerUse;
    /** The power tier the job needs in full (0: none). */
    public int tier;
    public @Nullable Item catalyst;
    public int catalystCrafts = 10;
    /** What the worn-out catalyst leaves as, the optional filter, and the heat sent out while working. */
    public @Nullable Item spentCatalyst, filter;
    public float heatOut;
    public boolean vented;
    /** Its products are recovered from waste or a spent catalyst (the production panel counts them apart). */
    public boolean recovered;
    /** Burns any fuel of a kind (a filter consumer): its inputs are not a fixed list. */
    public boolean anyFuel;
    /** Makes one of its outputs per craft, picked at random by weight (a separator), so it has no fixed rate per output. */
    public boolean randomOutput;
    /** That fuel: which items (one per craft), and which liquids with how much per tick; null when it takes no such fuel. */
    public @Nullable Boolf<Item> itemFuel;
    public @Nullable Boolf<Liquid> liquidFuel;
    public float liquidFuelAmount;
    /** The configuration that sets a {@link Jobs} block to this job. */
    public @Nullable Object config;

    /**
     * What a block does with a recipe of a {@link Jobs} block, or (recipe null) a fixed crafter's own job; null if it
     * isn't a crafter or a generator.
     */
    public static @Nullable MachineIO of(Block b, @Nullable Object recipe){
        if(recipe != null) return jobs(b).find(j -> j.recipe == recipe);
        if(!cache.containsKey(b)) cache.put(b, read(b));
        return cache.get(b);
    }

    /**
     * Everything a block can make: the jobs of a {@link Jobs} block, the fixed one of any other crafter or generator, none
     * for other blocks. Code that asks what a machine takes or makes reads it from here, so a new kind of crafter only
     * needs teaching to {@link #read}.
     */
    public static Seq<MachineIO> jobs(Block b){
        Seq<MachineIO> jobs = jobsCache.get(b);
        if(jobs == null){
            jobs = new Seq<>();
            if(b instanceof Jobs j){
                jobs.addAll(j.jobs());
            }else{
                MachineIO io = of(b, null);
                if(io != null) jobs.add(io);
            }
            jobsCache.put(b, jobs);
        }
        return jobs;
    }

    /** Whether a block's work needs heat from adjacent heaters: a heat crafter, or a {@link Jobs} block with a heated job. */
    public static boolean needsHeat(Block b){
        return b instanceof HeatCrafter || (b instanceof Jobs j && j.needsHeat());
    }

    public @Nullable UnlockableContent product(){
        if(out.any()) return out.first().item;
        if(liqOut.any()) return liqOut.first().liquid;
        return null;
    }

    /** Whether this job makes the item or liquid. */
    public boolean makes(UnlockableContent c){
        return spentCatalyst == c || out.contains(s -> s.item == c) || liqOut.contains(s -> s.liquid == c);
    }

    /** Whether this job takes the item or liquid: as an input, its catalyst, its filter or its fuel. */
    public boolean needs(UnlockableContent c){
        return catalyst == c || filter == c || in.contains(s -> s.item == c) || liqIn.contains(s -> s.liquid == c)
            || (itemFuel != null && c instanceof Item i && itemFuel.get(i)) || (liquidFuel != null && c instanceof Liquid l && liquidFuel.get(l));
    }

    /** Per second of the main product at full speed (a separator makes one random result per craft, by weight). */
    public float productRate(){
        if(block instanceof Separator s){
            int sum = 0;
            for(ItemStack st : s.results) sum += st.amount;
            return sum <= 0 ? 0f : s.results[0].amount / (float)sum / seconds;
        }
        if(out.any()) return out.first().amount / seconds;
        if(liqOut.any()) return liqOut.first().amount * 60f;
        return 0f;
    }

    public int itemsPerCraft(){
        int n = 0;
        for(ItemStack s : in) n += s.amount;
        return n;
    }

    /** A fixed crafter's or generator's job; null for other blocks, and for a {@link Jobs} block, which has no fixed one. */
    static @Nullable MachineIO read(Block b){
        if(b instanceof Jobs || !(b instanceof GenericCrafter) && !(b instanceof Separator) && !(b instanceof PowerGenerator)) return null;
        MachineIO j = new MachineIO();
        j.block = b;
        j.readConsumers(b);
        j.readOutputs(b);
        if(b instanceof Extra e) e.addTo(j);
        if(!(b instanceof PowerGenerator) && j.in.isEmpty() && j.liqIn.isEmpty() && j.out.isEmpty() && j.liqOut.isEmpty()) return null;
        if(j.seconds <= 0f) j.seconds = 1f;
        return j;
    }

    /** A fixed block's inputs and power, from its consumers (optional ones, such as boosters, left out). */
    void readConsumers(Block b){
        for(Consume c : b.consumers){
            //the explosion when an explosive item burns is a side effect, not a second fuel
            if(c.optional || c instanceof ConsumeItemExplode) continue;
            if(c instanceof ConsumeItems ci){
                in.addAll(ci.items);
            }else if(c instanceof ConsumeLiquid cl){
                liqIn.add(new LiquidStack(cl.liquid, cl.amount));
            }else if(c instanceof ConsumeLiquids cls){
                liqIn.addAll(cls.liquids);
            }else if(c instanceof ConsumeItemFilter f){
                anyFuel = true;
                itemFuel = f.filter;
            }else if(c instanceof ConsumeLiquidFilter f){
                anyFuel = true;
                liquidFuel = f.filter;
                liquidFuelAmount = f.amount;
            }else if(c instanceof ConsumeItemDynamic){
                anyFuel = true;
            }
        }
        if(b.consPower != null) powerUse = b.consPower.usage;
    }

    /** A fixed block's outputs and time per craft (a generator's: per item burnt), and its heat. */
    void readOutputs(Block b){
        if(b instanceof GenericCrafter g){
            if(g.outputItems != null) out.addAll(g.outputItems);
            if(g.outputLiquids != null) liqOut.addAll(g.outputLiquids);
            if(g.liquidOutputDirections != null && g.liquidOutputDirections.length > 0 && g.liquidOutputDirections[0] >= 0) sides = g.liquidOutputDirections;
            seconds = g.craftTime / 60f;
        }else if(b instanceof Separator s){
            for(ItemStack st : s.results) out.add(new ItemStack(st.item, 1));
            seconds = s.craftTime / 60f;
            randomOutput = true;
        }else{
            seconds = (b instanceof ConsumeGenerator cg ? cg.itemDuration : b instanceof NuclearReactor nr ? nr.itemDuration
                : b instanceof ImpactReactor ir ? ir.itemDuration : 60f) / 60f;
        }
        if(b instanceof HeatCrafter hc) heat = hc.heatRequirement;
        if(b instanceof HeatProducer hp) heatOut = hp.heatOutput;
    }
}
