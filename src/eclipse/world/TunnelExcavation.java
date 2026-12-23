package eclipse.world;

import arc.math.geom.*;
import arc.struct.*;
import mindustry.content.*;
import mindustry.world.*;

import static mindustry.Vars.*;

/** Pure helpers for tunnel boring: tile safety rules, stress math, and row scans. */
public class TunnelExcavation{
    public static final int RW = 8;
    public static final int BASE_ALLOWANCE = 6;
    public static final float PAUSE_STRESS = 0.85f;
    public static final int COLLAPSE_CAP = 120;

    /** Vanilla dark floor used as tunnel marker. */
    public static final Block MARKER_FLOOR = Blocks.darkPanel3;

    /** Natural rubble wall used to refill collapses. */
    public static final Block RUBBLE_WALL = Blocks.stoneWall;

    public static boolean isProtected(Tile tile){
        if(tile == null) return true;
        if(tile.build != null) return true;
        // never dig ore/resource tiles
        if(tile.floor() != null && tile.floor().itemDrop != null) return true;
        if(tile.overlay() != null && tile.overlay().itemDrop != null) return true;
        Block wall = tile.block();
        if(wall == null) return false;
        // player-placed/synthetic blocks are protected (player walls have builds, but be safe)
        if(wall.synthetic()) return true;
        // non-solid special map blocks (except air) are protected
        if(!wall.solid && wall != Blocks.air) return true;
        return false;
    }

    /** Natural static wall that a borer may remove (including unbreakable natural walls). */
    public static boolean isDiggableWall(Tile tile){
        if(tile == null || isProtected(tile)) return false;
        Block wall = tile.block();
        if(wall == Blocks.air || wall == null) return false;
        if(tile.build != null) return false;
        if(tile.floor() != null && tile.floor().itemDrop != null) return false;
        if(tile.overlay() != null && tile.overlay().itemDrop != null) return false;
        // natural solid wall (static mountain walls, dunes, etc.); exclude synthetic/player content
        return wall.solid && !wall.synthetic();
    }

    /** A row tile is already open/passable for boring (no wall/build, not protected). */
    public static boolean isPassableOpen(Tile tile){
        if(tile == null) return false;
        if(tile.build != null) return false;
        if(tile.floor() != null && tile.floor().itemDrop != null) return false;
        if(tile.overlay() != null && tile.overlay().itemDrop != null) return false;
        Block wall = tile.block();
        return wall == Blocks.air || wall == null;
    }

    /** Open excavated tunnel tile: marker floor and no wall/building. */
    public static boolean isOpenTunnel(Tile tile, Block markerFloor){
        if(tile == null || tile.build != null) return false;
        Block wall = tile.block();
        if(wall != Blocks.air && wall != null) return false;
        return tile.floor() == markerFloor;
    }

    /** Chebyshev window count of open excavated tunnel tiles. */
    public static int loadNear(int cx, int cy, int rw, Block markerFloor){
        int load = 0;
        for(int dx = -rw; dx <= rw; dx++){
            for(int dy = -rw; dy <= rw; dy++){
                Tile t = world.tile(cx + dx, cy + dy);
                if(isOpenTunnel(t, markerFloor)) load++;
            }
        }
        return load;
    }

    public static float stress(int load, int capacitySum){
        return load / (float)Math.max(capacitySum + BASE_ALLOWANCE, 1);
    }

    /** 0 green, 1 yellow, 2 orange, 3 red, 4 overload. */
    public static int stage(float stress){
        if(stress > 1f) return 4;
        if(stress >= PAUSE_STRESS) return 3;
        if(stress >= 0.7f) return 2;
        if(stress >= 0.4f) return 1;
        return 0;
    }

    public static boolean within(int x, int y, int cx, int cy, int r){
        return Math.max(Math.abs(x - cx), Math.abs(y - cy)) <= r;
    }

    /**
     * Counts contiguous rows from a front that are already clear for tunnel purposes.
     * A row is clear when every tile is passable-open (air, no build, no ore) or an excavated marker tile.
     * Stops at first row that is not clear (wall/protected/out of bounds).
     */
    public static int contiguousClearRows(int frontX, int frontY, int stepDx, int stepDy, int perpDx, int perpDy,
                                          int maxDist, int halfWidth, Block markerFloor){
        int rows = 0;
        for(int i = 0; i < maxDist; i++){
            int cx = frontX + stepDx * i;
            int cy = frontY + stepDy * i;
            if(!rowClear(cx, cy, perpDx, perpDy, halfWidth, markerFloor)) break;
            rows++;
        }
        return rows;
    }

    public static boolean rowClear(int cx, int cy, int perpDx, int perpDy, int halfWidth, Block markerFloor){
        for(int o = -halfWidth; o <= halfWidth; o++){
            Tile t = world.tile(cx + perpDx * o, cy + perpDy * o);
            if(t == null) return false;
            if(tileOreProtected(t)) return false;
            if(t.build != null) return false;
            if(isOpenTunnel(t, markerFloor)) continue;
            if(isPassableOpen(t)) continue;
            return false;
        }
        return true;
    }

    /** Marks already-open/passable tiles in a row with the tunnel marker floor (no load gain). */
    public static void markPassableRow(int cx, int cy, int perpDx, int perpDy, int halfWidth, Block markerFloor){
        for(int o = -halfWidth; o <= halfWidth; o++){
            Tile t = world.tile(cx + perpDx * o, cy + perpDy * o);
            if(t == null || t.build != null || tileOreProtected(t)) continue;
            if(isPassableOpen(t) && t.floor() != markerFloor){
                t.setFloorNet(markerFloor);
            }
        }
    }

    public static boolean tileOreProtected(Tile tile){
        if(tile == null) return false;
        return (tile.floor() != null && tile.floor().itemDrop != null)
            || (tile.overlay() != null && tile.overlay().itemDrop != null);
    }

    /** A row can be bored now: every tile is diggable wall or already passable-open (no protected tiles). */
    public static boolean rowCanBeBored(int cx, int cy, int perpDx, int perpDy, int halfWidth){
        for(int o = -halfWidth; o <= halfWidth; o++){
            Tile t = world.tile(cx + perpDx * o, cy + perpDy * o);
            if(t == null) return false;
            if(isDiggableWall(t) || isPassableOpen(t)) continue;
            return false;
        }
        return true;
    }

    /** Counts how many tiles in a row would become newly open tunnel if bored. */
    public static int rowNewOpenCount(int cx, int cy, int perpDx, int perpDy, int halfWidth){
        int n = 0;
        for(int o = -halfWidth; o <= halfWidth; o++){
            Tile t = world.tile(cx + perpDx * o, cy + perpDy * o);
            if(t == null) continue;
            if(isDiggableWall(t)) n++; // already-open tiles don't add load
        }
        return n;
    }

    /** Marks/digs a row: removes diggable walls, sets marker floor on diggable/passable tiles. */
    public static void boreRow(int cx, int cy, int perpDx, int perpDy, int halfWidth, Block markerFloor){
        for(int o = -halfWidth; o <= halfWidth; o++){
            Tile t = world.tile(cx + perpDx * o, cy + perpDy * o);
            if(t == null) continue;
            if(isDiggableWall(t)){
                t.removeNet();
                t.setFloorNet(markerFloor);
            }else if(isPassableOpen(t)){
                t.setFloorNet(markerFloor);
            }
        }
    }

    /**
     * Collapses excavated tunnel tiles around a center. Flood-fills 4-way over open tunnel tiles within rw,
     * capped. Refills only open excavated tunnel tiles (no build, no protection, no ore).
     */
    public static int collapseAt(int cx, int cy, int rw, Block markerFloor, Block rubbleWall){
        IntQueue qx = new IntQueue();
        IntQueue qy = new IntQueue();
        IntSet seen = new IntSet();
        int filled = 0;

        // seed: any open tunnel tile in the window, starting closest to center
        for(int r = 0; r <= rw && filled + qx.size < COLLAPSE_CAP; r++){
            for(int dx = -r; dx <= r; dx++){
                for(int dy = -r; dy <= r; dy++){
                    if(Math.max(Math.abs(dx), Math.abs(dy)) != r) continue;
                    trySeed(cx + dx, cy + dy, cx, cy, rw, markerFloor, seen, qx, qy);
                }
            }
        }

        while(!qx.isEmpty() && filled < COLLAPSE_CAP){
            int x = qx.removeFirst();
            int y = qy.removeFirst();
            Tile t = world.tile(x, y);
            if(t == null) continue;
            if(!isOpenTunnel(t, markerFloor)) continue;
            if(t.build != null) continue;
            if(tileOreProtected(t)) continue;

            t.setNet(rubbleWall);
            filled++;

            enqueue(x + 1, y, cx, cy, rw, markerFloor, seen, qx, qy);
            enqueue(x - 1, y, cx, cy, rw, markerFloor, seen, qx, qy);
            enqueue(x, y + 1, cx, cy, rw, markerFloor, seen, qx, qy);
            enqueue(x, y - 1, cx, cy, rw, markerFloor, seen, qx, qy);
        }
        return filled;
    }

    private static void trySeed(int x, int y, int cx, int cy, int rw, Block markerFloor, IntSet seen, IntQueue qx, IntQueue qy){
        if(!within(x, y, cx, cy, rw)) return;
        int key = Point2.pack(x, y);
        if(seen.contains(key)) return;
        Tile t = world.tile(x, y);
        if(!isOpenTunnel(t, markerFloor)) return;
        seen.add(key);
        qx.addLast(x);
        qy.addLast(y);
    }

    private static void enqueue(int x, int y, int cx, int cy, int rw, Block markerFloor, IntSet seen, IntQueue qx, IntQueue qy){
        if(!within(x, y, cx, cy, rw)) return;
        int key = Point2.pack(x, y);
        if(seen.contains(key)) return;
        Tile t = world.tile(x, y);
        if(!isOpenTunnel(t, markerFloor)) return;
        seen.add(key);
        qx.addLast(x);
        qy.addLast(y);
    }
}
