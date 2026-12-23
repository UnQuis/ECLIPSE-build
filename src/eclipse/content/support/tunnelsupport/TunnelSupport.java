package eclipse.content.support.tunnelsupport;

import arc.*;
import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.util.*;
import eclipse.defs.*;
import eclipse.world.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.gen.*;
import mindustry.graphics.*;
import mindustry.type.Category;
import mindustry.ui.*;
import mindustry.world.*;
import mindustry.world.meta.*;
import mindustry.world.Tile;

import static mindustry.Vars.*;
import static mindustry.type.ItemStack.*;

public class TunnelSupport extends BlockDefinition{
    public static Block tunnelSupport;

    public TunnelSupport(){
        name = "Tunnel Support";
        description = "Holds excavated tunnels. Stress shows by color (green/yellow/orange/red pulse): place more supports as tunnels grow, or collapse will reset the dug section.";
    }

    @Override
    public Block create(){
        return tunnelSupport = new SupportBlock("tunnel-support", 18, 6){{
            requirements(Category.effect, with(Items.lead, 20, Items.graphite, 15, Items.metaglass, 10));
            health = 180;
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.illuminator;
    }

    @Override
    public Content menuAfter(){
        return Blocks.illuminator;
    }

    /** Shared support block logic. */
    public static class SupportBlock extends Block{
        public final int capacity;
        public final int radius;

        public SupportBlock(String name, int capacity, int radius){
            super(name);
            this.capacity = capacity;
            this.radius = radius;
            size = 1;
            solid = true;
            update = true;
            buildCostMultiplier = 2f;
        }

        @Override
        public void setBars(){
            super.setBars();
            addBar("stress", (SupportBuild b) -> new Bar(
                () -> "Stress " + (int)(b.stress * 100f) + "%",
                b::stageColor,
                () -> Mathf.clamp(b.stress)
            ));
        }

        public class SupportBuild extends Building{
            public float stress;
            public int stage;

            @Override
            public void updateTile(){
                int load = TunnelExcavation.loadNear(tile.x, tile.y, radius, TunnelExcavation.MARKER_FLOOR);
                int cap = capacitySum();
                stress = TunnelExcavation.stress(load, cap);
                stage = TunnelExcavation.stage(stress);

                if(stress > 1f && !state.isEditor() && state.isGame()){
                    int r = Math.max(radius, TunnelExcavation.RW);
                    TunnelExcavation.collapseAt(tile.x, tile.y, r, TunnelExcavation.MARKER_FLOOR, TunnelExcavation.RUBBLE_WALL);
                    // recompute after collapse
                    load = TunnelExcavation.loadNear(tile.x, tile.y, radius, TunnelExcavation.MARKER_FLOOR);
                    cap = capacitySum();
                    stress = TunnelExcavation.stress(load, cap);
                    stage = TunnelExcavation.stage(stress);
                }
            }

            @Override
            public void onRemoved(){
                super.onRemoved();
                if(state.isEditor() || !state.isGame()) return;
                // this support is gone; check remaining capacity around its former position
                int r = Math.max(radius, TunnelExcavation.RW);
                int load = TunnelExcavation.loadNear(tile.x, tile.y, r, TunnelExcavation.MARKER_FLOOR);
                int cap = capacitySumExcluding(this);
                float s = TunnelExcavation.stress(load, cap);
                if(s > 1f){
                    TunnelExcavation.collapseAt(tile.x, tile.y, r, TunnelExcavation.MARKER_FLOOR, TunnelExcavation.RUBBLE_WALL);
                }
            }

            public int capacitySum(){
                return capacitySumExcluding(null);
            }

            public int capacitySumExcluding(Building exclude){
                int sum = 0;
                int r = radius;
                for(int dx = -r; dx <= r; dx++){
                    for(int dy = -r; dy <= r; dy++){
                        Tile t = world.tile(tile.x + dx, tile.y + dy);
                        if(t == null) continue;
                        Building b = t.build;
                        if(!(b instanceof SupportBuild sb)) continue;
                        if(b == exclude) continue;
                        SupportBlock sbBlock = (SupportBlock)sb.block;
                        if(TunnelExcavation.within(tile.x, tile.y, t.x, t.y, sbBlock.radius)){
                            sum += sbBlock.capacity;
                        }
                    }
                }
                return sum;
            }

            public Color stageColor(){
                switch(stage){
                    case 1: return Color.valueOf("ffe36a");
                    case 2: return Color.valueOf("ff9a4a");
                    case 3: return Mathf.absin(Time.time, 6f, 1f) > 0.5f ? Color.valueOf("ff4a4a") : Color.valueOf("ffb0a0");
                    case 4: return Mathf.absin(Time.time, 3f, 1f) > 0.5f ? Color.valueOf("ff1f1f") : Color.valueOf("ffb0b0");
                    default: return Color.valueOf("7dff7a");
                }
            }

            @Override
            public void draw(){
                super.draw();
                Draw.z(Layer.blockOver);
                Draw.color(stageColor(), 0.25f + (stage >= 3 ? Mathf.absin(Time.time, 4f, 0.2f) : 0.05f));
                Fill.square(x, y, size * tilesize / 2f - 1f);
                Draw.reset();

                if(stage >= 2){
                    Draw.z(Layer.effect);
                    Lines.stroke(1f);
                    Draw.color(stageColor(), 0.7f);
                    Lines.square(x, y, size * tilesize / 2f - 0.5f);
                    Draw.reset();
                }
            }

            @Override
            public void drawLight(){
                Drawf.light(x, y, 24f, stageColor(), 0.6f);
            }
        }
    }
}
