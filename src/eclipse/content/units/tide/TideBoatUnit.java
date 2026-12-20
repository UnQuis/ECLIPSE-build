package eclipse.content.units.tide;

import mindustry.entities.EntityCollisions.*;
import mindustry.gen.*;
import mindustry.world.*;

import static mindustry.Vars.*;

/**
 * The Tide boats' entity: blocked by terrain walls, but it drives over buildings (player walls too) as before.
 * Registered by name, so saves and clients know it.
 */
public class TideBoatUnit extends UnitEntity{
    static int id;

    static void register(){
        id = EntityMapping.register("eclipse-tide-boat", TideBoatUnit::new);
    }

    /** A solid tile without a building: a terrain wall (or the map edge). */
    static boolean terrain(int x, int y){
        Tile tile = world.tile(x, y);
        return tile == null || (tile.solid() && tile.build == null);
    }

    @Override
    public SolidPred solidity(){
        return isFlying() ? null : TideBoatUnit::terrain;
    }

    @Override
    public int classId(){
        return id;
    }
}
