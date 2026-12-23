package eclipse.ui;

import arc.*;
import arc.graphics.g2d.*;
import arc.math.geom.*;
import eclipse.*;
import eclipse.content.machines.*;
import mindustry.core.*;
import mindustry.game.EventType.*;
import mindustry.gen.*;
import mindustry.graphics.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.production.*;

import static mindustry.Vars.*;

/**
 * Liquid outputs by side (desktop): coloured arrows at each fixed output side of a machine, while placing it (next to the
 * game's own liquid icons) and while hovering a built ECLIPSE machine (icons and arrows). The other placement hints are
 * in {@link eclipse.qol.production.PlacementHints}; both follow the Placement hints setting.
 */
public class LiquidArrows{

    public static void init(){
        if(headless) return;
        Events.run(Trigger.draw, LiquidArrows::draw);
    }

    static void draw(){
        if(!state.isGame() || player == null || mobile || Core.scene.hasMouse() || !EclipseSettings.placementHints.on()) return;
        Vec2 m = Core.input.mouseWorld();
        Block selected = control.input.block;
        Draw.z(Layer.overlayUI);
        if(selected != null){
            int tx = World.toTile(m.x - selected.offset), ty = World.toTile(m.y - selected.offset);
            int rotation = selected.rotate ? control.input.rotation : 0;
            if(selected instanceof RecipeCrafter rc){
                //lastConfig is only set by a pick, and is then what the placed machine gets
                Recipe r = rc.recipeOf(rc.lastConfig);
                if(r == null) r = rc.recipes.find(x -> x.liquidSides.length > 0);
                if(r != null) recipeArrows(rc, r, tx * tilesize + selected.offset, ty * tilesize + selected.offset, rotation);
            }else if(selected instanceof GenericCrafter g){
                outputArrows(g, tx * tilesize + selected.offset, ty * tilesize + selected.offset, rotation, false);
            }
        }else{
            Building b = world.buildWorld(m.x, m.y);
            if(b instanceof RecipeCrafter.RecipeBuild r && r.recipe != null){
                recipeArrows((RecipeCrafter)b.block, r.recipe, b.x, b.y, b.rotation);
            }else if(b != null && b.block instanceof GenericCrafter g && EclipseMod.owns(b.block)){
                outputArrows(g, b.x, b.y, b.rotation, true);
            }
        }
        Draw.reset();
    }

    /** Arrows for a universal machine's recipe with fixed liquid output sides. */
    static void recipeArrows(RecipeCrafter rc, Recipe r, float x, float y, int rotation){
        for(int i = 0; i < r.liquidOutputs.length; i++){
            if(r.sideOf(i) >= 0) arrow(rc, r.liquidOutputs[i].liquid, r.sideOf(i), x, y, rotation);
        }
    }

    /** An arrow (and, for built machines, the liquid's icon) at each side with a fixed liquid output. */
    static void outputArrows(GenericCrafter g, float x, float y, int rotation, boolean icons){
        if(g.outputLiquids == null || g.liquidOutputDirections == null) return;
        if(icons) g.drawOverlay(x, y, g.rotate ? rotation : 0);
        for(int i = 0; i < g.outputLiquids.length && i < g.liquidOutputDirections.length; i++){
            int dir = g.liquidOutputDirections[i];
            if(dir == -1) continue;
            arrow(g, g.outputLiquids[i].liquid, dir, x, y, rotation);
        }
    }

    /** One arrow at a fixed liquid output side, in the liquid's colour. */
    static void arrow(Block g, Liquid liquid, int dir, float x, float y, int rotation){
        int d = (dir + (g.rotate ? rotation : 0)) % 4;
        //outward and sideways unit vectors; the arrow sits just inside the edge, pointing out (the liquid icon is just outside)
        float ux = Geometry.d4x(d), uy = Geometry.d4y(d), sx = -uy, sy = ux, edge = g.size * tilesize / 2f;
        float bx = x + ux * (edge - 4f), by = y + uy * (edge - 4f), tipX = x + ux * (edge - 0.5f), tipY = y + uy * (edge - 0.5f);
        Draw.color(Pal.darkestGray);
        Fill.tri(bx + sx * 2.9f - ux * 0.8f, by + sy * 2.9f - uy * 0.8f, bx - sx * 2.9f - ux * 0.8f, by - sy * 2.9f - uy * 0.8f, tipX + ux * 1f, tipY + uy * 1f);
        Draw.color(liquid.color);
        Fill.tri(bx + sx * 2f, by + sy * 2f, bx - sx * 2f, by - sy * 2f, tipX, tipY);
    }
}
