package eclipse.content.support.titaniumsupport;

import arc.Core;
import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.util.*;
import eclipse.defs.*;
import eclipse.world.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.game.*;
import mindustry.gen.*;
import mindustry.graphics.*;
import mindustry.type.*;
import mindustry.ui.*;
import mindustry.world.*;
import mindustry.world.meta.*;

import static eclipse.content.materials.titanium.Titanium.*;
import static mindustry.Vars.*;
import static mindustry.type.ItemStack.*;

/** Doc v1 support: 2x2, cap 16, reach 5. Shows stress stage by color + lamps. */
public class TitaniumSupport extends BlockDefinition{
    public static Block titaniumSupport;

    public TitaniumSupport(){
        name = "Titanium Support";
        description = "Holds excavated tunnels. Carries load from nearby dug tiles within reach. Overload causes cave-ins.";
        wiki = "Place on dug tunnel tiles. Stress rises as nearby excavated area grows or surrounding rock is removed.";
    }

    @Override
    public Block create(){
        return titaniumSupport = new SupportBlock("titanium-support"){{
            requirements(Category.effect, with(Items.titanium, 40, Items.titanium, 20));
            size = 2;
            health = 240;
            solid = true;
            update = true;
            configurable = false;
            buildCostMultiplier = 1f;
            capacity = 16;
            reach = 5;
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.surgeWall; // placeholder, adjusted later in tree
    }

    @Override
    public Content menuAfter(){
        return Blocks.illuminator;
    }

    public static class SupportBlock extends Block implements TunnelExcavation.SupportBlockMarker{
        public int capacity = 16;
        public int reach = 5;

        public SupportBlock(String name){
            super(name);
        }

        @Override
        public int supportReach(){ return reach; }
        @Override
        public int supportCapacity(){ return capacity; }

        @Override
        public void setBars(){
            super.setBars();
            addBar("stress", (SupportBuild b) -> new Bar(
                () -> Core.bundle.format("bar.stress", (int)(b.stressRatio() * 100f)),
                () -> b.stageColor(),
                () -> Mathf.clamp(b.stressRatio())
            ));
        }

        @Override
        public boolean canPlaceOn(Tile tile, Team team, int rotation){
            // doc: supports can only be placed on dug tiles.
            if(tile == null) return false;
            for(int dx = 0; dx < size; dx++){
                for(int dy = 0; dy < size; dy++){
                    Tile t = world.tile(tile.x + dx, tile.y + dy);
                    if(t == null || !TunnelExcavation.isDug(t)) return false;
                }
            }
            return super.canPlaceOn(tile, team, rotation);
        }

        @Override
        public void drawPlace(int x, int y, int rotation, boolean valid){
            super.drawPlace(x, y, rotation, valid);
            Drawf.dashSquare(Pal.accent, x * tilesize + offset, y * tilesize + offset, reach * tilesize);
        }

        public class SupportBuild extends Building{
            public float loadCarried = 0f;
            public float stress = 0f;

            @Override
            public void updateTile(){
                // v1: recompute periodically
                if((timer.get(0, 30f))){
                    recalcStress();
                }
            }

            public void recalcStress(){
                float baseLoad = TunnelExcavation.loadForSupport(this, reach);
                float share = TunnelExcavation.rockRemovedShare(tile.x, tile.y);
                float mult = TunnelExcavation.rockLossMultiplier(share);
                loadCarried = baseLoad * mult;
                stress = loadCarried / Math.max(capacity, 1);
            }

            public float stressRatio(){
                return stress;
            }

            public int stage(){
                if(stress > 1f) return 4;
                if(stress > 0.75f) return 3;
                if(stress > 0.5f) return 2;
                return 1; // below 50%
            }

            public Color stageColor(){
                return switch(stage()){
                    case 1 -> Color.valueOf("7dff7a");
                    case 2 -> Color.valueOf("ffe36a");
                    case 3 -> Color.valueOf("ff9a4a");
                    default -> Mathf.absin(Time.time, 6f, 1f) > 0.5f ? Color.valueOf("ff4a4a") : Color.valueOf("7a1e1e");
                };
            }

            @Override
            public void draw(){
                super.draw();
                // lamps (1-4) as small lit squares
                int lamps = Math.min(stage(), 4);
                for(int i = 0; i < lamps; i++){
                    float a = -((lamps - 1) * 1.5f) + i * 3f;
                    Draw.color(stageColor());
                    Fill.square(x + a, y - size * tilesize / 2f + 2f, 0.8f);
                }
                Draw.reset();
            }

            @Override
            public void drawLight(){
                Drawf.light(x, y, 16f, stageColor(), 0.35f);
            }
        }
    }
}
