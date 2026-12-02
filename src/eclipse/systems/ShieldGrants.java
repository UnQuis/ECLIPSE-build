package eclipse.systems;

import arc.struct.*;
import arc.util.io.*;
import mindustry.gen.*;

import static mindustry.Vars.*;

/**
 * The shield one source (a Unit Shield Beacon, a shield drone) has given to units. It works through the units' own
 * shield value, but only tops a unit up to a cap and remembers what it gave. So it never overwrites a unit's native
 * shield, overlapping sources can't stack past the cap, and what it gave can be taken back. Damage eats shield first,
 * so a grant shrinks as the unit is hit. Only the server changes unit shields.
 */
public class ShieldGrants{
    /** unit id -> shield this source gave and the unit still has. */
    final IntFloatMap granted = new IntFloatMap();
    final IntSeq gone = new IntSeq();

    /** Tops the unit up towards `cap`, by at most `perPass` and at most `pool`. Returns what it gave. */
    public float topUp(Unit u, float cap, float perPass, float pool){
        float mine = Math.min(granted.get(u.id, 0f), u.shield);
        float add = Math.min(Math.min(cap - u.shield, perPass), pool);
        if(add > 0.01f){
            u.shield += add;
            mine += add;
        }else{
            add = 0f;
        }
        if(mine > 0f){
            granted.put(u.id, mine);
        }else{
            granted.remove(u.id, 0f);
        }
        return add;
    }

    /** Takes back what this source gave every unit not in `keep`. */
    public void revokeExcept(IntSet keep){
        gone.clear();
        for(IntFloatMap.Entry e : granted.entries()){
            if(!keep.contains(e.key)) gone.add(e.key);
        }
        for(int i = 0; i < gone.size; i++) revoke(gone.get(i));
    }

    /** Takes back everything this source gave. */
    public void revokeAll(){
        for(IntFloatMap.Entry e : granted.entries()) takeBack(e.key, e.value);
        granted.clear();
    }

    void revoke(int unitId){
        takeBack(unitId, granted.remove(unitId, 0f));
    }

    void takeBack(int unitId, float amount){
        if(net.client()) return;
        Unit u = Groups.unit.getByID(unitId);
        if(u != null && !u.dead) u.shield = Math.max(0f, u.shield - amount);
    }

    /** Total shield currently given. */
    public float total(){
        float sum = 0f;
        for(IntFloatMap.Entry e : granted.entries()) sum += e.value;
        return sum;
    }

    /** Unit ids survive saving, so a saved grant can still be taken back after loading. */
    public void write(Writes write){
        write.i(granted.size);
        for(IntFloatMap.Entry e : granted.entries()){
            write.i(e.key);
            write.f(e.value);
        }
    }

    public void read(Reads read){
        granted.clear();
        int n = read.i();
        for(int i = 0; i < n; i++) granted.put(read.i(), read.f());
    }
}
