package eclipse.qol.production;

import arc.*;
import arc.func.*;
import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.math.geom.*;
import arc.struct.*;
import arc.util.*;
import mindustry.core.*;
import mindustry.ctype.*;
import mindustry.game.EventType.*;
import mindustry.gen.*;
import mindustry.graphics.*;
import mindustry.world.*;
import mindustry.world.blocks.heat.*;
import mindustry.world.blocks.production.*;
import mindustry.world.blocks.production.HeatCrafter.*;

import static mindustry.Vars.*;

/**
 * Hints drawn in the world while placing (desktop):
 * <ul>
 * <li>Heat: while placing a heater, the block in front of it is outlined with how much heat it would get and what it
 * needs, or a warning if it does not use heat.</li>
 * <li>Ratios: while placing a machine next to one that feeds it (or that it feeds), how many suppliers keep one
 * consumer running, from both machines' rates.</li>
 * </ul>
 */
public class PlacementHints{
    /** A heater whose heat depends on where it is placed (on hot rock, say). */
    public interface PlacedHeat{
        float heatAt(int tx, int ty);
    }

    /** Whether the hints show; a mod that has a setting for them points this at the setting. */
    public static Boolp enabled = () -> true;

    public static void init(){
        if(headless) return;
        Events.run(Trigger.draw, PlacementHints::draw);
    }

    static void draw(){
        if(!state.isGame() || player == null || mobile || Core.scene.hasMouse() || !enabled.get()) return;
        Block selected = control.input.block;
        if(selected == null) return;
        Vec2 m = Core.input.mouseWorld();
        int tx = World.toTile(m.x - selected.offset), ty = World.toTile(m.y - selected.offset);
        Draw.z(Layer.overlayUI);
        if(selected instanceof HeatProducer heater) heatPreview(heater, tx, ty, selected.rotate ? control.input.rotation : 0);
        ratioHint(selected, tx, ty);
        Draw.reset();
    }

    static final ObjectFloatMap<UnlockableContent> nIn = new ObjectFloatMap<>(), nOut = new ObjectFloatMap<>(),
        bIn = new ObjectFloatMap<>(), bOut = new ObjectFloatMap<>();

    /** The last ratio hint: where it was for, and how long ago (its neighbours can change while the cursor rests). */
    static @Nullable Block hintBlock;
    static @Nullable Object hintConfig;
    static int hintX, hintY;
    static float hintAge;
    static String hint = "";

    /** Supplier/consumer ratios with the machines touching a crafter about to be placed at (tx, ty). */
    static void ratioHint(Block block, int tx, int ty){
        if(!(block instanceof GenericCrafter)) return;
        if(block != hintBlock || block.lastConfig != hintConfig || tx != hintX || ty != hintY || (hintAge += Time.delta) > 30f){
            hintBlock = block;
            hintConfig = block.lastConfig;
            hintX = tx;
            hintY = ty;
            hintAge = 0f;
            hint = ratios(block, tx, ty);
        }
        if(!hint.isEmpty()) block.drawPlaceText(hint, tx, ty + block.size / 2 + 1, true);
    }

    /** The ratio lines, joined, or "" when no neighbour feeds the block or takes from it. */
    static String ratios(Block block, int tx, int ty){
        int lo = (block.size - 1) / 2, hi = block.size / 2;
        ObjectSet<Building> near = new ObjectSet<>();
        for(int x = tx - lo - 1; x <= tx + hi + 1; x++){
            for(int y = ty - lo - 1; y <= ty + hi + 1; y++){
                boolean edgeX = x == tx - lo - 1 || x == tx + hi + 1, edgeY = y == ty - lo - 1 || y == ty + hi + 1;
                if(edgeX == edgeY) continue; //inside the footprint, or a corner (not touching)
                Building b = world.build(x, y);
                if(b != null && b.team == player.team()) near.add(b);
            }
        }
        if(near.isEmpty()) return "";
        //a machine with several jobs: the one it will start with, or else each job it could do here
        Seq<MachineIO> candidates = new Seq<>();
        if(block instanceof MachineIO.Jobs j){
            MachineIO picked = j.placing();
            candidates.addAll(picked != null ? Seq.with(picked) : MachineIO.jobs(block).select(RecipeTree.usable::get));
        }else{
            candidates.add(MachineIO.of(block, null));
        }
        Seq<String> lines = new Seq<>();
        for(Building n : near){
            nIn.clear();
            nOut.clear();
            if(!Rates.base(n, nIn, nOut)) continue;
            for(MachineIO job : candidates){
                bIn.clear();
                bOut.clear();
                if(!Rates.base(block, job, bIn, bOut)) continue;
                int before = lines.size;
                for(var e : bIn) if(nOut.get(e.key, 0f) > 0f){
                    lines.add(Core.bundle.format("eclipse-hint.ratio-in", Strings.autoFixed(e.value / nOut.get(e.key, 0f), 2), n.block.localizedName, e.key.localizedName));
                }
                for(var e : bOut) if(nIn.get(e.key, 0f) > 0f){
                    lines.add(Core.bundle.format("eclipse-hint.ratio-out", Strings.autoFixed(nIn.get(e.key, 0f) / e.value, 2), n.block.localizedName, e.key.localizedName));
                }
                if(lines.size > before) break; //the first job that links to this neighbour
            }
            if(lines.size >= 3) break;
        }
        return lines.toString(" | ");
    }

    /** The building on the tile right in front of a block of this size placed at (tx, ty) facing rotation (odd or even size). */
    public static @Nullable Building heatTarget(Block heater, int tx, int ty, int rotation){
        int dx = Geometry.d4x(rotation), dy = Geometry.d4y(rotation), s = heater.size;
        int fx = tx + (dx > 0 ? s / 2 + 1 : dx < 0 ? -(s - 1) / 2 - 1 : 0);
        int fy = ty + (dy > 0 ? s / 2 + 1 : dy < 0 ? -(s - 1) / 2 - 1 : 0);
        return world.build(fx, fy);
    }

    /** Outlines the block a heater would heat, with the heat it adds and what that block needs. */
    static void heatPreview(HeatProducer heater, int tx, int ty, int rotation){
        Building target = heatTarget(heater, tx, ty, rotation);
        if(target == null) return;

        float heat = heater instanceof PlacedHeat p ? p.heatAt(tx, ty) : heater.heatOutput;
        String text;
        Color color;
        float need = -1f, now = 0f;
        if(target instanceof HeatCrafterBuild h){
            need = h.heatRequirement();
            now = h.heat;
        }else if(target instanceof HeatConsumer c && MachineIO.needsHeat(target.block)){
            need = c.heatRequirement();
            for(float side : c.sideHeat()) now += side;
        }
        //a machine with several jobs takes heat only for some of them; with none of those it is no heat consumer
        boolean noHeatUse = target.block instanceof MachineIO.Jobs && !MachineIO.needsHeat(target.block);
        if(need >= 0f){
            boolean enough = now + heat >= need - 0.001f;
            text = Core.bundle.format("eclipse-hint.heat-to", Strings.autoFixed(heat, 1), target.block.localizedName, Strings.autoFixed(now + heat, 1), Strings.autoFixed(need, 1));
            color = enough ? Pal.accent : Pal.lightOrange;
        }else if(!noHeatUse && (target instanceof HeatBlock || target instanceof HeatConsumer)){
            text = Core.bundle.format("eclipse-hint.heat-relay", Strings.autoFixed(heat, 1), target.block.localizedName);
            color = Pal.accent;
        }else{
            text = Core.bundle.format("eclipse-hint.heat-waste", target.block.localizedName);
            color = Pal.remove;
        }
        Lines.stroke(1f, color);
        Lines.square(target.x, target.y, target.block.size * tilesize / 2f + 1f);
        Draw.reset();
        target.block.drawPlaceText(text, target.tileX(), target.tileY(), color != Pal.remove);
    }
}
