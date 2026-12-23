package eclipse.content.machines.tunnelboreendpoint;

import arc.*;
import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.math.geom.*;
import arc.util.*;
import arc.util.io.*;
import eclipse.content.support.tunnelsupport.TunnelSupport.SupportBlock;
import eclipse.content.support.tunnelsupport.TunnelSupport.SupportBlock.SupportBuild;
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

import static mindustry.Vars.*;
import static mindustry.type.ItemStack.*;

public class TunnelBoreEndpoint extends BlockDefinition{
    public static Block tunnelBoreEndpoint;

    public TunnelBoreEndpoint(){
        name = "Tunnel Bore Endpoint";
        description = "Place two on opposite sides of a mountain and link them. Bores a 3-tile tunnel slowly and expensively. Needs tunnel supports; stress turns yellow/orange/red before collapse.";
    }

    @Override
    public Block create(){
        return tunnelBoreEndpoint = new Block("tunnel-bore-endpoint"){
            {
                requirements(Category.production, with(Items.lead, 120, Items.graphite, 80, Items.silicon, 60, Items.titanium, 90, Items.thorium, 40));
                size = 3;
                health = 900;
                solid = true;
                update = true;
                configurable = true;
                saveConfig = true;
                rotate = true;
                drawArrow = true;
                hasPower = true;
                consumePower(12f);

                config(Point2.class, (BoreBuild b, Point2 p) -> b.setLink(Point2.pack(p.x + b.tile.x, p.y + b.tile.y)));
                config(Integer.class, (BoreBuild b, Integer pos) -> b.setLink(pos));
                configClear((BoreBuild b) -> b.setLink(-1));
            }

            final int maxLength = 64;
            final float boreInterval = 360f;

            @Override
            public void setStats(){
                super.setStats();
                stats.add(Stat.range, maxLength, StatUnit.blocks);
                stats.add(Stat.powerUse, 12f * 60f, StatUnit.powerSecond);
            }

            @Override
            public void setBars(){
                super.setBars();
                addBar("progress", (BoreBuild b) -> new Bar(
                    () -> "Progress " + b.progressSteps + "/" + Math.max(b.linkDistance(), 0),
                    () -> Pal.accent,
                    () -> b.linkDistance() <= 0 ? 0f : Mathf.clamp((float)b.progressSteps / b.linkDistance())
                ));
                addBar("stress", (BoreBuild b) -> new Bar(
                    () -> "Stress " + (int)(b.lastStress * 100f) + "%",
                    b::stressColor,
                    () -> Mathf.clamp(b.lastStress)
                ));
                addBar("status", (BoreBuild b) -> new Bar(
                    () -> "Status: " + b.status,
                    () -> Pal.lightishGray,
                    () -> b.isLinkedValid() || b.link == -1 ? 1f : 0f
                ));
            }

            @Override
            public void drawPlace(int x, int y, int rotation, boolean valid){
                super.drawPlace(x, y, rotation, valid);
                int dx = Geometry.d4x(rotation), dy = Geometry.d4y(rotation);
                int px = Geometry.d4x((rotation + 1) % 4), py = Geometry.d4y((rotation + 1) % 4);
                float fx = x * tilesize + offset + dx * size * tilesize / 2f;
                float fy = y * tilesize + offset + dy * size * tilesize / 2f;
                Lines.stroke(1f, Pal.accent);
                Lines.line(fx + px * tilesize, fy + py * tilesize, fx + dx * maxLength * tilesize + px * tilesize, fy + dy * maxLength * tilesize + py * tilesize);
                Lines.line(fx - px * tilesize, fy - py * tilesize, fx + dx * maxLength * tilesize - px * tilesize, fy + dy * maxLength * tilesize - py * tilesize);
                Draw.reset();
            }

            public boolean canLinkTo(BoreBuild self, Building other){
                if(other == null || !(other instanceof BoreBuild b)) return false;
                if(other.team != self.team) return false;
                if(other == self) return false;
                if(b.block.size != size) return false;
                // opposite facing
                if(((self.rotation + 2) % 4) != b.rotation) return false;
                int dx = Geometry.d4x(self.rotation), dy = Geometry.d4y(self.rotation);
                int px = Math.abs(Geometry.d4x((self.rotation + 1) % 4)), py = Math.abs(Geometry.d4y((self.rotation + 1) % 4));
                int ox = b.tile.x - self.tile.x;
                int oy = b.tile.y - self.tile.y;
                // must be on same axis (no perpendicular offset)
                if(px == 1 && ox != 0) return false;
                if(py == 1 && oy != 0) return false;
                int dist = ox * dx + oy * dy;
                return dist > 0 && dist <= maxLength;
            }

            class BoreBuild extends Building{
                public int link = -1;
                public int progressSteps = 0;
                public float boreTimer = 0f;
                public float lastStress = 0f;
                public String status = "no-link";

                @Override
                public Point2 config(){
                    return link == -1 ? null : Point2.unpack(link);
                }

                public void setLink(int pos){
                    if(pos == link) return;

                    // clear old partner if it was linked back to us
                    if(link != -1 && link != pos){
                        Building old = world.build(link);
                        if(old instanceof BoreBuild ob && ob.link == this.pos()){
                            ob.link = -1;
                            ob.progressSteps = 0;
                            ob.boreTimer = 0f;
                            ob.status = "no-link";
                        }
                    }

                    if(pos == -1){
                        link = -1;
                        progressSteps = 0;
                        boreTimer = 0f;
                        status = "no-link";
                        return;
                    }

                    Building other = world.build(pos);
                    if(other instanceof BoreBuild b && canLinkTo(this, other)){
                        // detach other's previous partner
                        if(b.link != -1 && b.link != this.pos()){
                            Building old2 = world.build(b.link);
                            if(old2 instanceof BoreBuild ob2 && ob2.link == b.pos()){
                                ob2.link = -1;
                                ob2.progressSteps = 0;
                                ob2.boreTimer = 0f;
                                ob2.status = "no-link";
                            }
                        }
                        link = pos;
                        b.link = this.pos();
                        progressSteps = TunnelExcavation.contiguousClearRows(frontX(), frontY(), dirX(), dirY(), perpX(), perpY(), linkDistance(), 1, TunnelExcavation.MARKER_FLOOR);
                        b.progressSteps = TunnelExcavation.contiguousClearRows(b.frontX(), b.frontY(), b.dirX(), b.dirY(), b.perpX(), b.perpY(), b.linkDistance(), 1, TunnelExcavation.MARKER_FLOOR);
                        markClearedRows(progressSteps);
                        b.markClearedRows(b.progressSteps);
                        status = "linked";
                        b.status = "linked";
                    }else{
                        link = -1;
                        progressSteps = 0;
                        boreTimer = 0f;
                        status = "no-link";
                    }
                }

                int dirX(){ return Geometry.d4x(rotation); }
                int dirY(){ return Geometry.d4y(rotation); }
                int perpX(){ return Geometry.d4x((rotation + 1) % 4); }
                int perpY(){ return Geometry.d4y((rotation + 1) % 4); }

                int frontX(){
                    // first row outside the 3x3 footprint
                    return tile.x + dirX() * (size / 2 + 1);
                }
                int frontY(){
                    return tile.y + dirY() * (size / 2 + 1);
                }

                int linkDistance(){
                    if(link == -1) return 0;
                    Building other = world.build(link);
                    if(!(other instanceof BoreBuild b)) return 0;
                    int ox = b.tile.x - tile.x;
                    int oy = b.tile.y - tile.y;
                    return Math.max(0, Math.abs(ox * dirX() + oy * dirY()) - size); // rows between fronts
                }

                BoreBuild linked(){
                    if(link == -1) return null;
                    Building other = world.build(link);
                    if(other instanceof BoreBuild b && canLinkTo(this, b)) return b;
                    if(other instanceof BoreBuild b && canLinkTo(b, this)) return b; // tolerate already-linked pair
                    return other instanceof BoreBuild b && b.link == pos() ? b : null;
                }

                boolean isLinkedValid(){
                    BoreBuild b = linked();
                    return b != null && b.link == pos();
                }

                @Override
                public boolean onConfigureBuildTapped(Building other){
                    if(this == other){
                        configure(-1);
                        return false;
                    }
                    if(other instanceof BoreBuild b && canLinkTo(this, b)){
                        configure(b.pos());
                        return false;
                    }
                    return true;
                }

                @Override
                public void drawConfigure(){
                    Drawf.dashCircle(x, y, maxLength * tilesize, Pal.accent);
                    if(link != -1){
                        Building other = world.build(link);
                        if(other != null) Drawf.square(other.x, other.y, other.block.size * tilesize / 2f + 1f, Pal.place);
                    }
                }

                @Override
                public void draw(){
                    super.draw();
                    if(link == -1) return;
                    BoreBuild b = linked();
                    if(b == null) return;
                    Draw.z(Layer.power);
                    Lines.stroke(1f, Pal.accent);
                    Lines.line(x, y, b.x, b.y);
                    Draw.reset();
                }

                @Override
                public void updateTile(){
                    if(link == -1){
                        status = "no-link";
                        lastStress = 0f;
                        return;
                    }
                    BoreBuild other = linked();
                    if(other == null || !isLinkedValid()){
                        status = "bad-link";
                        lastStress = 0f;
                        return;
                    }
                    // keep progress consistent with world (handles relink/collapse/reload)
                    progressSteps = Mathf.clamp(TunnelExcavation.contiguousClearRows(frontX(), frontY(), dirX(), dirY(), perpX(), perpY(), linkDistance(), 1, TunnelExcavation.MARKER_FLOOR), 0, linkDistance());
                    markClearedRows(progressSteps);

                    int dist = linkDistance();
                    int otherProgress = Mathf.clamp(TunnelExcavation.contiguousClearRows(other.frontX(), other.frontY(), other.dirX(), other.dirY(), other.perpX(), other.perpY(), dist, 1, TunnelExcavation.MARKER_FLOOR), 0, dist);
                    if(progressSteps + otherProgress >= dist){
                        status = "complete";
                        lastStress = localStress(progressSteps);
                        return;
                    }

                    // collapse check: if existing tunnel around front is overloaded, collapse locally
                    float existing = localStress(progressSteps);
                    lastStress = existing;
                    if(existing > 1f && !state.isEditor()){
                        int cx = frontX() + dirX() * Math.max(progressSteps - 1, 0);
                        int cy = frontY() + dirY() * Math.max(progressSteps - 1, 0);
                        TunnelExcavation.collapseAt(cx, cy, TunnelExcavation.RW, TunnelExcavation.MARKER_FLOOR, TunnelExcavation.RUBBLE_WALL);
                        progressSteps = Mathf.clamp(TunnelExcavation.contiguousClearRows(frontX(), frontY(), dirX(), dirY(), perpX(), perpY(), dist, 1, TunnelExcavation.MARKER_FLOOR), 0, dist);
                        markClearedRows(progressSteps);
                        status = "collapsed";
                        lastStress = localStress(progressSteps);
                        return;
                    }

                    if(!canConsume() || !enabled){
                        status = "no-power";
                        return;
                    }

                    // next row this side would dig
                    int nx = frontX() + dirX() * progressSteps;
                    int ny = frontY() + dirY() * progressSteps;
                    if(!TunnelExcavation.rowCanBeBored(nx, ny, perpX(), perpY(), 1)){
                        status = "blocked";
                        lastStress = localStress(progressSteps);
                        return;
                    }

                    float projected = projectedStress(nx, ny);
                    lastStress = projected;
                    if(projected > 1f && !state.isEditor()){
                        TunnelExcavation.collapseAt(nx, ny, TunnelExcavation.RW, TunnelExcavation.MARKER_FLOOR, TunnelExcavation.RUBBLE_WALL);
                        progressSteps = Mathf.clamp(TunnelExcavation.contiguousClearRows(frontX(), frontY(), dirX(), dirY(), perpX(), perpY(), dist, 1, TunnelExcavation.MARKER_FLOOR), 0, dist);
                        markClearedRows(progressSteps);
                        status = "collapsed";
                        lastStress = localStress(progressSteps);
                        return;
                    }
                    if(projected >= TunnelExcavation.PAUSE_STRESS){
                        status = "high-stress";
                        return;
                    }

                    boreTimer += edelta();
                    if(boreTimer >= boreInterval){
                        boreTimer = 0f;
                        // recheck at dig moment
                        if(!TunnelExcavation.rowCanBeBored(nx, ny, perpX(), perpY(), 1)) return;
                        float s = projectedStress(nx, ny);
                        lastStress = s;
                        if(s >= TunnelExcavation.PAUSE_STRESS){
                            status = "high-stress";
                            return;
                        }
                        TunnelExcavation.boreRow(nx, ny, perpX(), perpY(), 1, TunnelExcavation.MARKER_FLOOR);
                        progressSteps++;
                        status = "boring";
                    }else{
                        status = "boring";
                    }
                }

                float localStress(int steps){
                    int cx = frontX() + dirX() * Math.max(steps - 1, 0);
                    int cy = frontY() + dirY() * Math.max(steps - 1, 0);
                    int load = TunnelExcavation.loadNear(cx, cy, TunnelExcavation.RW, TunnelExcavation.MARKER_FLOOR);
                    int cap = supportCapacityNear(cx, cy, TunnelExcavation.RW);
                    return TunnelExcavation.stress(load, cap);
                }

                float projectedStress(int rowCx, int rowCy){
                    int load = TunnelExcavation.loadNear(rowCx, rowCy, TunnelExcavation.RW, TunnelExcavation.MARKER_FLOOR);
                    load += TunnelExcavation.rowNewOpenCount(rowCx, rowCy, perpX(), perpY(), 1);
                    int cap = supportCapacityNear(rowCx, rowCy, TunnelExcavation.RW);
                    return TunnelExcavation.stress(load, cap);
                }

                void markClearedRows(int rows){
                    for(int i = 0; i < rows; i++){
                        TunnelExcavation.markPassableRow(frontX() + dirX() * i, frontY() + dirY() * i, perpX(), perpY(), 1, TunnelExcavation.MARKER_FLOOR);
                    }
                }

                int supportCapacityNear(int cx, int cy, int rw){
                    int sum = 0;
                    int scan = rw + 8; // cover supports whose radius reaches window
                    for(int dx = -scan; dx <= scan; dx++){
                        for(int dy = -scan; dy <= scan; dy++){
                            Tile t = world.tile(cx + dx, cy + dy);
                            if(t == null) continue;
                            Building b = t.build;
                            if(!(b instanceof SupportBuild sb)) continue;
                            if(b != t.build) continue;
                            SupportBlock block = (SupportBlock)sb.block;
                            if(TunnelExcavation.within(cx, cy, t.x, t.y, block.radius)){
                                sum += block.capacity;
                            }
                        }
                    }
                    return sum;
                }

                Color stressColor(){
                    switch(TunnelExcavation.stage(lastStress)){
                        case 1: return Color.valueOf("ffe36a");
                        case 2: return Color.valueOf("ff9a4a");
                        case 3: return Color.valueOf("ff4a4a");
                        case 4: return Color.valueOf("ff1f1f");
                        default: return Color.valueOf("7dff7a");
                    }
                }

                @Override
                public void write(Writes write){
                    super.write(write);
                    write.i(link);
                    write.i(progressSteps);
                    write.f(boreTimer);
                }

                @Override
                public void read(Reads read, byte revision){
                    super.read(read, revision);
                    link = read.i();
                    progressSteps = read.i();
                    boreTimer = read.f();
                }
            }
        };
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.laserDrill;
    }

    @Override
    public Content menuAfter(){
        return Blocks.laserDrill;
    }
}
