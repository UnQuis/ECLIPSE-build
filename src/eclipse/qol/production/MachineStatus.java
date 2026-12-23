package eclipse.qol.production;

import arc.*;
import arc.func.*;
import arc.graphics.*;
import arc.util.*;
import mindustry.ctype.*;
import mindustry.game.EventType.*;
import mindustry.gen.*;
import mindustry.graphics.*;
import mindustry.type.*;
import mindustry.ui.*;
import mindustry.world.*;
import mindustry.world.blocks.production.*;
import mindustry.world.blocks.production.GenericCrafter.*;
import mindustry.world.blocks.production.HeatCrafter.*;
import mindustry.world.consumers.*;

import static mindustry.Vars.*;

/**
 * Why a machine is not working, in words, e.g. "Stopped: Acidic Waste has nowhere to go" or "No heat (needs 10)". Vanilla
 * only shows a coloured dot. The production panel lists stopped machines by it and the stall overlay marks them; ECLIPSE
 * also shows it as a bar on its crafters. A mod's machine can add its own reasons ({@link Explained}).
 */
public class MachineStatus{
    /** A building that knows more about why it isn't working than its consumers tell (ECLIPSE's machines). */
    public interface Explained{
        /**
         * Checked before the inputs: sets why what it is set to can't run (nothing chosen, an output with nowhere to go)
         * and returns true, or returns false when nothing stops it there.
         */
        default boolean blocked(Status s){
            return false;
        }

        /**
         * Checked once every input is there: sets what the process itself is short of (a catalyst, pressure, heat, full
         * power) and returns true, or returns false to leave the status as it is.
         */
        default boolean processShort(Status s){
            return false;
        }
    }

    public enum Kind{working, disabled, outputFull, noPower, missing, noCatalyst, noHeat, pressurizing, lowHeat, noRecipe, autoWaiting, underpowered, heatShort,
        /** Working, but a toxic byproduct is vented because nothing takes it. */
        venting,
        /** No recipe: the saved one moved to another machine ({@link Status#block}). */
        moved,
        /** The recipe waits until the team has made it by its separate line ({@link Status#content}: what names it). */
        unlearned}

    public static class Status{
        public Kind kind = Kind.working;
        public @Nullable UnlockableContent content;
        /** Heat required (noHeat), or a fraction 0-1 (lowHeat speed, pressurizing progress, underpowered grid satisfaction). */
        public float value;
        /** Power per second needed (underpowered). */
        public float need;
        /** The machine a recipe moved to (moved). */
        public @Nullable Block block;
        /** Crafts' worth of filter left while working (0: no filter in use). */
        public int filterLeft;
        /** What is poisoning the running recipe's catalyst, or null. */
        public @Nullable UnlockableContent poisonedBy;

        /** A copy of another status (the wiki keeps why a machine stopped after the machine moves on). */
        public Status copy(Status o){
            kind = o.kind;
            content = o.content;
            value = o.value;
            need = o.need;
            block = o.block;
            filterLeft = o.filterLeft;
            poisonedBy = o.poisonedBy;
            return this;
        }

        public Status set(Kind kind, @Nullable UnlockableContent content, float value){
            this.kind = kind;
            this.content = content;
            this.value = value;
            return this;
        }

        public boolean problem(){
            return kind != Kind.working && kind != Kind.lowHeat && kind != Kind.pressurizing && kind != Kind.venting;
        }

        public String text(){
            String name = content == null ? "" : content.localizedName;
            return switch(kind){
                case working -> Core.bundle.get("eclipse-status.working")
                    + (filterLeft > 0 ? " · " + Core.bundle.format("eclipse-status.filter", filterLeft) : "")
                    + (poisonedBy != null ? " · " + Core.bundle.format("eclipse-status.poisoned", poisonedBy.localizedName) : "");
                case disabled -> Core.bundle.get("eclipse-status.disabled");
                case outputFull -> Core.bundle.format("eclipse-status.output-full", name);
                case noPower -> Core.bundle.get("eclipse-status.no-power");
                case missing -> content == null ? Core.bundle.get("eclipse-status.missing-fuel") : Core.bundle.format("eclipse-status.missing", name);
                case noCatalyst -> Core.bundle.format("eclipse-status.no-catalyst", name);
                case noHeat -> Core.bundle.format("eclipse-status.no-heat", Strings.autoFixed(value, 1));
                case pressurizing -> Core.bundle.format("eclipse-status.pressurizing", Math.round(value * 100));
                case lowHeat -> Core.bundle.format("eclipse-status.low-heat", Math.round(value * 100));
                case noRecipe -> Core.bundle.get("eclipse-status.no-recipe");
                case autoWaiting -> Core.bundle.get("eclipse-status.auto-waiting");
                case heatShort -> Core.bundle.format("eclipse-status.heat-short", Strings.autoFixed(value, 1), Strings.autoFixed(need, 1));
                case underpowered -> Core.bundle.format("eclipse-status.underpowered", Strings.autoFixed(need, 1), (int)(value * 100));
                case venting -> Core.bundle.format("eclipse-status.venting", name);
                case moved -> Core.bundle.format("eclipse-status.moved", block == null ? "" : block.localizedName);
                case unlearned -> Core.bundle.format("eclipse-status.unlearned", name);
            };
        }

        public Color color(){
            return kind == Kind.working ? Pal.heal : problem() ? Pal.remove : Pal.accent;
        }
    }

    /** What is holding a machine back, checked in the order a player should fix it. */
    public static Status of(Building b){
        return of(b, new Status());
    }

    /** {@link #of(Building)} written into the caller's status, for callers that ask every frame or tick. */
    public static Status of(Building b, Status s){
        s.set(Kind.working, null, 0f);
        s.need = 0f;
        s.block = null;
        s.filterLeft = 0;
        s.poisonedBy = null;
        if(!b.enabled) return s.set(Kind.disabled, null, 0f);
        if(outputBlocked(b, s) != null) return s;

        for(Consume c : b.block.consumers){
            if(c.optional) continue;
            //a stopped machine reports its liquids as unusable (they scale with its own speed): check what is actually there
            if(c instanceof ConsumeLiquidsDynamic cd ? !Structs.contains(cd.liquids.get(b), st -> b.liquids.get(st.liquid) < st.amount) : c.efficiency(b) > 0.0001f) continue;
            if(c instanceof ConsumePower) return s.set(Kind.noPower, null, 0f);
            return s.set(Kind.missing, missingOf(b, c), 0f);
        }
        return processShort(b, s);
    }

    /** No job chosen, or an output with nowhere to go: the status, or null if the machine can get rid of its products. */
    static @Nullable Status outputBlocked(Building b, Status s){
        if(b instanceof Explained e && e.blocked(s)) return s;

        //a machine with several jobs: only its job's outputs count, and it checks those itself
        if(b.block instanceof GenericCrafter g && b instanceof GenericCrafterBuild && !(b instanceof MachineIO.Working)){
            if(g.outputItems != null){
                for(ItemStack out : g.outputItems) if(b.items.get(out.item) + out.amount > g.itemCapacity) return s.set(Kind.outputFull, out.item, 0f);
            }
            if(g.outputLiquids != null && !g.ignoreLiquidFullness){
                LiquidStack full = null;
                boolean allFull = true;
                for(LiquidStack out : g.outputLiquids){
                    if(b.liquids.get(out.liquid) >= g.liquidCapacity - 0.001f){
                        if(full == null) full = out;
                    }else{
                        allFull = false;
                    }
                }
                //a crafter that dumps extra liquid only stops when every output is full
                if(full != null && (!g.dumpExtraLiquid || allFull)) return s.set(Kind.outputFull, full.liquid, 0f);
            }
        }
        return null;
    }

    /** Inputs all there, but the process itself is short of heat (or what a mod's machine says); the status as it is otherwise. */
    static Status processShort(Building b, Status s){
        if(b instanceof Explained e && e.processShort(s)) return s;

        if(b instanceof HeatCrafterBuild h){
            float need = h.heatRequirement();
            if(need > 0f && h.heat <= 0.001f) return s.set(Kind.noHeat, null, need);
            if(need > 0f && h.heat < need) return s.set(Kind.lowHeat, null, h.heat / need);
        }
        return s;
    }

    /** The input a consumer is waiting for (null for "any fuel"). */
    static @Nullable UnlockableContent missingOf(Building b, Consume c){
        if(c instanceof ConsumeItems ci){
            for(ItemStack st : ci.items) if(b.items.get(st.item) < st.amount) return st.item;
        }
        if(c instanceof ConsumeItemDynamic cd){
            for(ItemStack st : cd.items.get(b)) if(b.items.get(st.item) < st.amount) return st.item;
        }
        if(c instanceof ConsumeLiquidsDynamic cd){
            for(LiquidStack st : cd.liquids.get(b)) if(b.liquids.get(st.liquid) < st.amount) return st.liquid;
        }
        if(c instanceof ConsumeLiquid cl) return cl.liquid;
        if(c instanceof ConsumeLiquids cls){
            for(LiquidStack st : cls.liquids) if(b.liquids.get(st.liquid) < st.amount) return st.liquid;
            return cls.liquids.length > 0 ? cls.liquids[0].liquid : null;
        }
        return null;
    }

    public static final String bar = "eclipse-status";
    /** The crafters that get the status bar. */
    public static Boolf<Block> barOn = b -> true;
    static boolean barsShown;

    /** The status bar on the crafters {@link #barOn} picks, if the setting is on once the game has loaded. */
    public static void install(Boolp setting){
        Events.on(ClientLoadEvent.class, e -> showBars(setting.get()));
    }

    /** Adds the status bar to those crafters, or takes it away again (the setting changed). */
    public static void showBars(boolean show){
        if(show == barsShown) return;
        barsShown = show;
        for(Block block : content.blocks()){
            if(!(block instanceof GenericCrafter) || !barOn.get(block)) continue;
            if(!show){
                block.removeBar(bar);
                continue;
            }
            block.addBar(bar, (GenericCrafterBuild b) -> {
                Status s = of(b, new Status());
                return new Bar(() -> of(b, s).text(), s::color, () -> 1f);
            });
        }
    }
}
