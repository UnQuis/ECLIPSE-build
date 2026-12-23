package eclipse.content.machines.boringmachine;

import arc.Core;
import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.math.geom.*;
import arc.util.*;
import arc.util.io.*;
import arc.util.Eachable;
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
import mindustry.entities.units.BuildPlan;

import static eclipse.content.materials.nitrogenchemistry.NitrogenChemistry.*;
import static mindustry.Vars.*;
import static mindustry.type.ItemStack.*;

/** Basic Boring Machine (doc v1): 2x2 pair, linked like a mass driver, blasts 3-wide route row by row. */
public class BoringMachine extends BlockDefinition{
    public static Block boringMachine;

    public BoringMachine(){
        name = "Boring Machine";
        description = "Links to another boring machine across rock and blasts a tunnel between them. Expensive to run and needs supports.";
        wiki = "Place two machines on opposite rock faces, link them, supply power/ANFO/Blast Compound/cryofluid, then start. Digging is slow and costly.";
    }

    @Override
    public Block create(){
        return boringMachine = new BoringMachineBlock("boring-machine"){{
            requirements(Category.production, with(Items.surgeAlloy, 80, Items.titanium, 120, Items.carbide, 60, Items.silicon, 80));
            size = 2;
            health = 900;
            solid = true;
            update = true;
            configurable = true;
            rotate = true;
            hasPower = true;
            hasItems = true;
            hasLiquids = true;
            itemCapacity = 40;
            liquidCapacity = 60f;
            consumePower(10f);
            // cryofluid optional for v1 (doc wants 3/s); supply it when available
            // consumeLiquid(Liquids.cryofluid, 3f / 60f);

            config(Integer.class, (BoringBuild b, Integer p) -> b.configureLink(p));
            config(Point2.class, (BoringBuild b, Point2 p) -> b.configureLink(Point2.pack(p.x + b.tileX(), p.y + b.tileY())));
            configClear((BoringBuild b) -> b.clearLink());
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.laserDrill;
    }

    @Override
    public Content menuAfter(){
        return Blocks.blastDrill;
    }

    public static class BoringMachineBlock extends Block{
        public int maxLength = 30;
        public int minRock = 3;
        public float boreTime = 60f * 5f; // 5s per row
        public int maxWidthSide = 2; // gives width 2..5 (1+1+1 center) with left/right up to 2

        public BoringMachineBlock(String name){
            super(name);
        }

        @Override
        public void setBars(){
            super.setBars();
            addBar("progress", (BoringBuild b) -> new Bar(
                () -> Core.bundle.format("bar.progress", b.progress, b.routeLength()),
                () -> Pal.accent,
                () -> b.routeLength() <= 0 ? 0f : (float)b.progress / b.routeLength()
            ));
            addBar("status", (BoringBuild b) -> new Bar(() -> b.statusText(), () -> b.statusColor(), () -> 1f));
        }

        @Override
        public void drawPlanConfig(BuildPlan plan, Eachable<BuildPlan> list){
            drawPlanConfigCenter(plan, plan.config, "block-" + name + "-full", false);
        }

        public class BoringBuild extends Building{
            public int link = -1;
            public int progress = 0; // rows dug from this side
            public float timer = 0f;
            public int left = 0; // width control (2-wide to match 2x2 machine)
            public int right = 1;
            public boolean outcropRoute = false;
            public boolean routeChecked = false;

            @Override
            public boolean acceptItem(Building source, Item item){
                return (item == anfo || item == Items.blastCompound) && items.get(item) < itemCapacity;
            }

            @Override
            public boolean acceptLiquid(Building source, Liquid liquid){
                return hasLiquids && liquid == Liquids.cryofluid && liquids.get(liquid) < liquidCapacity - 0.001f;
            }

            public int routeLength(){
                if(link == -1) return 0;
                Building other = world.build(link);
                if(!(other instanceof BoringBuild ob) || other.block != block) return 0;
                return Math.max(0, distTo(ob) - 1);
            }

            public int distTo(BoringBuild other){
                // distance in tiles between fronts along axis
                int dx = Geometry.d4x(rotation);
                int dy = Geometry.d4y(rotation);
                // project difference
                int ddx = other.tile.x - tile.x;
                int ddy = other.tile.y - tile.y;
                return Math.abs(ddx * dx + ddy * dy);
            }

            public boolean canLinkTo(BoringBuild other){
                if(other == null || other == this || other.block != block || other.team != team) return false;
                if((rotation + 2) % 4 != other.rotation) return false;
                int dx = Geometry.d4x(rotation);
                int dy = Geometry.d4y(rotation);
                int px = -dy, py = dx;
                int ddx = other.tile.x - tile.x;
                int ddy = other.tile.y - tile.y;
                // must be on same axis (no perpendicular offset)
                if(ddx * px + ddy * py != 0) return false;
                int dist = ddx * dx + ddy * dy;
                if(dist <= 0) return false; // must be in front
                int len = dist - 1;
                if(len < minRock || len > maxLength) return false;
                return true;
            }

            @Override
            public boolean onConfigureBuildTapped(Building other){
                if(this == other){
                    if(link != -1){
                        configure(-1);
                        return false;
                    }
                    return true;
                }
                if(other instanceof BoringBuild ob && ob.block == block){
                    if(link == other.pos()){
                        configure(-1);
                        return false;
                    }
                    if(canLinkTo(ob)){
                        configure(other.pos());
                        return false;
                    }
                }
                return true;
            }

            @Override
            public void drawConfigure(){
                super.drawConfigure();
                Drawf.square(x, y, block.size * tilesize / 2f + 1f, Pal.accent);
                Building other = world.build(link);
                if(other instanceof BoringBuild ob && ob.block == block){
                    Drawf.square(other.x, other.y, other.block.size * tilesize / 2f + 1f, Pal.place);
                    Drawf.line(Pal.accent, x, y, other.x, other.y);
                }

            }

            @Override
            public Point2 config(){
                return link == -1 ? null : Point2.unpack(link);
            }

            public void configureLink(int pos){
                if(pos == -1){
                    clearLink();
                    return;
                }
                Building other = world.build(pos);
                if(other instanceof BoringBuild ob && canLinkTo(ob)){
                    link = pos;
                    progress = 0;
                    timer = 0f;
                    routeChecked = false;
                }else{
                    clearLink();
                }
            }

            public void clearLink(){
                link = -1;
                progress = 0;
                timer = 0f;
                outcropRoute = false;
                routeChecked = false;
            }

            boolean hasBlastSupplies(){
                return items != null && items.has(anfo, 1) && items.has(Items.blastCompound, 1);
            }

            void consumeBlastSupplies(){
                if(items == null) return;
                items.remove(anfo, 1);
                items.remove(Items.blastCompound, 1);
            }

            @Override
            public void updateTile(){
                if(link == -1) return;
                Building other = world.build(link);
                if(!(other instanceof BoringBuild ob) || other.block != block || !canLinkTo(ob)){
                    clearLink();
                    return;
                }
                // only lower-pos side drives to avoid double work
                if(pos() > other.pos()) return;

                int len = routeLength();
                if(len <= 0) return;
                int totalProgress = progress + ob.progress;
                if(totalProgress >= len) return;

                if(!routeChecked){
                    outcropRoute = detectOutcropRoute(ob);
                    ob.outcropRoute = outcropRoute;
                    routeChecked = ob.routeChecked = true;
                }
                // outcrop is allowed (risky) per doc; don't hard-block

                if(!canConsume() || !ob.canConsume()) return;

                timer += edelta();
                if(timer < boreTime) return;

                // alternate sides
                BoringBuild actor = (progress <= ob.progress) ? this : ob;
                if(!actor.hasBlastSupplies()) return;
                int rowIndex = actor.progress; // from actor front
                if(!actor.digRow(ob, rowIndex)){
                    // blocked: don't consume endlessly; just wait
                    timer = 0f;
                    return;
                }
                actor.progress++;
                timer = 0f;
                consume();
                ob.consume();
                actor.consumeBlastSupplies();
            }

            boolean detectOutcropRoute(BoringBuild other){
                // if any rock in route belongs to formation <= 60, treat as outcrop
                int dx = Geometry.d4x(rotation);
                int dy = Geometry.d4y(rotation);
                int px = -dy, py = dx;
                int startX = frontX();
                int startY = frontY();
                int len = routeLength();
                for(int i = 0; i < len; i++){
                    for(int o = -left; o <= right; o++){
                        Tile t = world.tile(startX + dx * i + px * o, startY + dy * i + py * o);
                        if(t != null && TunnelExcavation.isRockLike(t)){
                            if(TunnelExcavation.isOutcrop(t)) return true;
                        }
                    }
                }
                return false;
            }

            int frontX(){
                int dx = Geometry.d4x(rotation);
                return tile.x + dx * (size / 2 + 1);
            }
            int frontY(){
                int dy = Geometry.d4y(rotation);
                return tile.y + dy * (size / 2 + 1);
            }

            boolean digRow(BoringBuild other, int rowIndex){
                int dx = Geometry.d4x(rotation);
                int dy = Geometry.d4y(rotation);
                int px = -dy, py = dx;
                int cx = frontX() + dx * rowIndex;
                int cy = frontY() + dy * rowIndex;

                // validate row
                for(int o = -left; o <= right; o++){
                    Tile t = world.tile(cx + px * o, cy + py * o);
                    if(t == null) return false;
                    if(TunnelExcavation.protectedArea(t)) return false;
                    if(t.build != null) return false;
                    if(t.floor() != null && t.floor().itemDrop != null) return false;
                    if(t.overlay() != null && t.overlay().itemDrop != null) return false;
                    // allow rock or already-open
                    Block wall = t.block();
                    boolean rock = TunnelExcavation.isRockLike(t);
                    boolean open = (wall == Blocks.air || wall == null);
                    if(!rock && !open) return false;
                }

                // dig
                for(int o = -left; o <= right; o++){
                    Tile t = world.tile(cx + px * o, cy + py * o);
                    if(t == null) continue;
                    if(TunnelExcavation.isRockLike(t)){
                        TunnelExcavation.markDug(t);
                        t.removeNet();
                    }
                    TunnelExcavation.applyTunnelFloor(t);
                }
                // TODO: stress/cave-in check (v1 next step)
                return true;
            }

            public String statusText(){
                if(link == -1) return "No link";
                Building other = world.build(link);
                if(!(other instanceof BoringBuild ob)) return "Bad link";
                if(routeLength() <= 0) return "Invalid route";
                if(outcropRoute) return "Route crosses outcrop";
                if(progress + ob.progress >= routeLength()) return "Complete";
                if(!canConsume() || !ob.canConsume()) return "No power";
                if(!hasBlastSupplies() || !ob.hasBlastSupplies()) return "No ANFO/Blast Compound";
                return "Boring";
            }

            public Color statusColor(){
                String s = statusText();
                return switch(s){
                    case "Boring" -> Pal.accent;
                    case "Complete" -> Pal.heal;
                    case "No power", "No ANFO/Blast Compound" -> Color.orange;
                    case "Route crosses outcrop" -> Pal.remove;
                    default -> Color.lightGray;
                };
            }


            @Override
            public void draw(){
                super.draw();
                if(link != -1){
                    Building other = world.build(link);
                    if(other instanceof BoringBuild ob){
                        Draw.z(Layer.blockOver);
                        Draw.color(Pal.accent);
                        Lines.stroke(1f);
                        Lines.line(x, y, other.x, other.y);

                        // bore laser effect (simple plasma-bore-like beam while active)
                        if(efficiency > 0.01f && !outcropRoute && progress + ob.progress < routeLength() && hasBlastSupplies() && canConsume()){
                            float dx = Geometry.d4x(rotation);
                            float dy = Geometry.d4y(rotation);
                            float px = -dy, py = dx;
                            float sx = x + dx * (size * tilesize / 2f);
                            float sy = y + dy * (size * tilesize / 2f);
                            float tx = frontX() * tilesize + dx * progress * tilesize + px * ((left + right) / 2f) * tilesize;
                            float ty = frontY() * tilesize + dy * progress * tilesize + py * ((left + right) / 2f) * tilesize;
                            float pulse = 0.6f + Mathf.absin(Time.time, 4f, 0.2f);

                            Draw.z(Layer.effect);
                            Draw.color(Color.valueOf("ffd06b"), Color.white, Mathf.absin(Time.time, 6f, 0.3f));
                            Lines.stroke(1.2f * pulse);
                            Lines.line(sx, sy, tx, ty);
                            Draw.color(Color.valueOf("ff8c5a"));
                            Lines.stroke(2.6f * pulse);
                            Lines.line(sx, sy, tx, ty);
                            Drawf.light(sx, sy, tx, ty, 14f, Color.valueOf("ffb36b"), 0.6f * efficiency);
                            Draw.reset();
                        }
                    }
                }
            }

            @Override
            public void write(Writes write){
                super.write(write);
                write.i(link);
                write.i(progress);
                write.f(timer);
                write.s(left);
                write.s(right);
                write.bool(outcropRoute);
                write.bool(routeChecked);
            }

            @Override
            public void read(Reads read, byte revision){
                super.read(read, revision);
                link = read.i();
                progress = read.i();
                timer = read.f();
                left = read.s();
                right = read.s();
                outcropRoute = read.bool();
                routeChecked = read.bool();
            }
        }
    }
}
