package eclipse.world;

import arc.math.*;
import arc.math.geom.*;
import arc.struct.*;
import mindustry.content.*;
import mindustry.game.*;
import mindustry.gen.*;
import mindustry.world.*;
import mindustry.world.blocks.storage.CoreBlock;

import static mindustry.Vars.*;

/** Helpers for terrain excavation (doc-aligned v1): tile rules, load/stress, outcrops, original-wall memory. */
public class TunnelExcavation{
    public static final int OUTCROP_MAX = 60;
    public static final int LOOSE_GROUP_SAFE = 12;
    public static final int ROCK_CHECK_RADIUS = 16;
    public static final float CAVEIN_WARNING_SECONDS = 45f;

    /** Original wall type for dug tiles (pos -> block). Not persisted to save yet (v1 limitation). */
    public static final IntMap<Block> originalWalls = new IntMap<>();

    public static int pos(int x, int y){ return Point2.pack(x, y); }

    public static boolean inBounds(int x, int y){
        return x >= 0 && y >= 0 && x < world.width() && y < world.height();
    }

    public static boolean protectedArea(Tile tile){
        if(tile == null || state == null) return true;
        try{
            // dark band / map edge build ban
            if(tile.floor() != null && !tile.floor().placeableOn && tile.block() == Blocks.air && tile.floor().isDeep()) return true;
            // drop zone around enemy ground spawns
            if(state.rules != null && state.rules.waves && state.rules.dropZoneRadius > 0f && spawner != null && spawner.getSpawns() != null){
                if(spawner.getSpawns().contains(t -> t != null && Mathf.dst(tile.x, tile.y, t.x, t.y) <= state.rules.dropZoneRadius / tilesize)) return true;
            }
            if(state.teams != null && state.rules != null){
                Team team = tile.team() == null ? Team.derelict : tile.team();
                if(state.teams.anyEnemyCoresWithin(team, tile.worldx(), tile.worldy(), state.rules.enemyCoreBuildRadius + tilesize)) return true;
            }
        }catch(Throwable ignored){}
        return false;
    }

    /** Natural wall tile that can be dug (not protected, not ore/resource indicator). */
    public static boolean isRock(Tile tile){
        if(tile == null || !inBounds(tile.x, tile.y)) return false;
        if(tile.build != null) return false;
        if(tile.floor() != null && tile.floor().itemDrop != null) return false;
        if(tile.overlay() != null && tile.overlay().itemDrop != null) return false;
        if(protectedArea(tile)) return false;
        Block wall = tile.block();
        if(wall == null || wall == Blocks.air) return false;
        if(wall.synthetic()) return false;
        return wall.solid && !wall.breakable && wall.isStatic();
    }

    /** Tile currently dug/open by excavation (no solid wall, no build, marked as dug). */
    public static boolean isDug(Tile tile){
        if(tile == null || tile.build != null) return false;
        Block wall = tile.block();
        if(wall != Blocks.air && wall != null) return false;
        return isTunnelFloor(tile) || originalWalls.containsKey(pos(tile.x, tile.y));
    }

    /** A dug tile is a loose/support-needing tile when it is not adjacent to rock. */
    public static boolean needsSupport(Tile tile){
        if(!isDug(tile)) return false;
        for(Point2 d : Geometry.d4){
            Tile n = world.tile(tile.x + d.x, tile.y + d.y);
            if(n != null && isRockLike(n)) return false;
        }
        return true;
    }

    /** Rock-like means natural rock wall currently present. */
    public static boolean isRockLike(Tile tile){
        if(tile == null) return false;
        Block wall = tile.block();
        return wall != null && wall != Blocks.air && !wall.synthetic() && wall.solid && !wall.breakable && wall.isStatic();
    }

    public static void markDug(Tile tile){
        if(tile == null) return;
        if(!originalWalls.containsKey(pos(tile.x, tile.y)) && isRockLike(tile)){
            originalWalls.put(pos(tile.x, tile.y), tile.block());
        }
    }

    public static Block originalWall(int x, int y){
        return originalWalls.get(pos(x, y), Blocks.stoneWall);
    }

    public static void clearOriginal(int x, int y){
        originalWalls.remove(pos(x, y));
    }

    /** Count connected rock formation size from a starting rock tile (4-way). */
    public static int rockFormationSize(Tile start, int limit){
        if(start == null || !isRockLike(start)) return 0;
        IntSet seen = new IntSet();
        IntQueue q = new IntQueue();
        q.addLast(pos(start.x, start.y));
        seen.add(pos(start.x, start.y));
        while(!q.isEmpty() && seen.size <= limit){
            int p = q.removeFirst();
            int x = Point2.x(p), y = Point2.y(p);
            for(Point2 d : Geometry.d4){
                int nx = x + d.x, ny = y + d.y;
                int np = pos(nx, ny);
                if(seen.contains(np)) continue;
                Tile t = world.tile(nx, ny);
                if(t == null || !isRockLike(t)) continue;
                seen.add(np);
                q.addLast(np);
                if(seen.size > limit) break;
            }
        }
        return seen.size;
    }

    public static boolean isOutcrop(Tile anyRockInFormation){
        return rockFormationSize(anyRockInFormation, OUTCROP_MAX + 1) <= OUTCROP_MAX;
    }

    /** Rock removed share within 16 tiles around a support center (0..1). */
    public static float rockRemovedShare(int cx, int cy){
        int total = 0, removed = 0;
        for(int dx = -ROCK_CHECK_RADIUS; dx <= ROCK_CHECK_RADIUS; dx++){
            for(int dy = -ROCK_CHECK_RADIUS; dy <= ROCK_CHECK_RADIUS; dy++){
                Tile t = world.tile(cx + dx, cy + dy);
                if(t == null) continue;
                boolean rockNow = isRockLike(t);
                boolean wasRock = rockNow || originalWalls.containsKey(pos(t.x, t.y));
                if(!wasRock) continue;
                total++;
                if(!rockNow) removed++;
            }
        }
        if(total == 0) return 0f;
        return (float)removed / total;
    }

    public static float rockLossMultiplier(float share){
        if(share <= 0.4f) return 1f;
        if(share >= 1f) return 5f;
        if(share <= 0.6f) return Mathf.lerp(1f, 1.75f, (share - 0.4f) / 0.2f);
        if(share <= 0.8f) return Mathf.lerp(1.75f, 2.5f, (share - 0.6f) / 0.2f);
        if(share <= 0.9f) return Mathf.lerp(2.5f, 3.75f, (share - 0.8f) / 0.1f);
        return Mathf.lerp(3.75f, 5f, (share - 0.9f) / 0.1f);
    }

    /** Place dark tunnel floor on a dug tile. */
    public static void applyTunnelFloor(Tile tile){
        if(tile == null) return;
        // keep existing floor unless it was a wall overlay situation; simplest: dark panel marker
        tile.setFloorNet(Blocks.darkPanel3);
    }

    public static boolean isTunnelFloor(Tile tile){
        return tile != null && tile.floor() == Blocks.darkPanel3;
    }

    /** Load assigned to a support build: count dug tiles needing support whose nearest support in reach is this one. */
    public static float loadForSupport(Building support, int reach){
        if(support == null) return 0f;
        int sx = support.tile.x;
        int sy = support.tile.y;
        int r = reach + 2; // scan area
        float load = 0f;
        for(int dx = -r; dx <= r; dx++){
            for(int dy = -r; dy <= r; dy++){
                Tile t = world.tile(sx + dx, sy + dy);
                if(t == null || !needsSupport(t)) continue;
                Building nearest = nearestSupport(t.x, t.y);
                if(nearest == support) load += 1f;
            }
        }
        return load;
    }

    public static Building nearestSupport(int x, int y){
        Building best = null;
        float bestDst = Float.MAX_VALUE;
        // scan supports in a reasonable radius
        int scan = 12;
        for(int dx = -scan; dx <= scan; dx++){
            for(int dy = -scan; dy <= scan; dy++){
                Tile t = world.tile(x + dx, y + dy);
                if(t == null) continue;
                Building b = t.build;
                if(b == null) continue;
                if(!(b.block instanceof SupportBlockMarker)) continue;
                SupportBlockMarker sb = (SupportBlockMarker)b.block;
                float dst = Mathf.dst(x, y, b.tile.x, b.tile.y);
                if(dst > sb.supportReach()) continue;
                // nearest by distance; tie-break by position for stability
                if(dst < bestDst || (dst == bestDst && (best == null || b.pos() < best.pos()))){
                    bestDst = dst;
                    best = b;
                }
            }
        }
        return best;
    }

    /** Loose dug tiles (need support but no nearest support in reach). */
    public static int countLooseTilesAround(int cx, int cy, int radius){
        int loose = 0;
        for(int dx = -radius; dx <= radius; dx++){
            for(int dy = -radius; dy <= radius; dy++){
                Tile t = world.tile(cx + dx, cy + dy);
                if(t == null || !needsSupport(t)) continue;
                if(nearestSupport(t.x, t.y) == null) loose++;
            }
        }
        return loose;
    }

    /** Marker interface for support blocks. */
    public interface SupportBlockMarker{
        int supportReach();
        int supportCapacity();
    }
}
