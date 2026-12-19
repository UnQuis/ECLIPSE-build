package eclipse.systems;

import eclipse.setup.*;
import mindustry.game.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.distribution.Conveyor.*;
import mindustry.world.blocks.production.*;

import static mindustry.Vars.*;

/**
 * AI bases on attack maps are built from vanilla blocks that feed drills straight into turrets and factories, with no
 * Stamp Mill between them. So AI teams' drills mine the metal, not its mineral (see {@link Minerals}).
 */
public class EnemyMining{

    /** Must run during loadContent, after vanilla content exists. Drills from other mods are left alone. */
    public static void patchVanillaDrills(){
        for(Block b : content.blocks()){
            if(b.minfo.mod != null) continue;
            if(b instanceof BurstDrill drill){
                drill.buildType = () -> drill.new BurstDrillBuild(){
                    @Override
                    public void offload(Item item){
                        super.offload(mined(team, item));
                    }
                };
            }else if(b instanceof Drill drill){
                drill.buildType = () -> drill.new DrillBuild(){
                    @Override
                    public void offload(Item item){
                        super.offload(mined(team, item));
                    }
                };
            }else if(b instanceof BeamDrill drill){
                //adds what it mines to its items, then reports it here
                drill.buildType = () -> drill.new BeamDrillBuild(){
                    @Override
                    public void produced(Item item){
                        Item metal = mined(team, item);
                        if(metal != item){
                            items.remove(item, 1);
                            items.add(metal, 1);
                        }
                        super.produced(metal);
                    }
                };
            }
        }
    }

    static Item mined(Team team, Item item){
        return team.isAI() && Minerals.isMineral(item) ? Minerals.metalOf(item) : item;
    }

    /**
     * Saves from before {@link #patchVanillaDrills} have AI belts full of minerals the turrets refuse; turn the minerals
     * AI buildings and belts hold into their metals. Call on WorldLoadEndEvent (server or single player).
     */
    public static void refineEnemyStock(){
        if(net.client() || state.rules.editor) return;
        for(Tile t : world.tiles){
            Building b = t.build;
            if(b == null || !t.isCenter() || b.items == null || !b.team.isAI()) continue;
            for(Item mineral : Minerals.minerals()){
                int amount = b.items.get(mineral);
                if(amount == 0) continue;
                b.items.remove(mineral, amount);
                b.items.add(Minerals.metalOf(mineral), amount);
            }
            if(b instanceof ConveyorBuild c){
                for(int i = 0; i < c.len; i++) c.ids[i] = mined(b.team, c.ids[i]);
            }
        }
    }
}
