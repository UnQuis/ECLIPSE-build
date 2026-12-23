package eclipse.world;

import arc.math.*;
import mindustry.content.*;
import mindustry.world.*;
import mindustry.world.blocks.storage.CoreBlock.*;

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
}
