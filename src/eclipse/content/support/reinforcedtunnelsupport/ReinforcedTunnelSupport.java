package eclipse.content.support.reinforcedtunnelsupport;

import eclipse.content.support.tunnelsupport.TunnelSupport;
import eclipse.content.support.tunnelsupport.TunnelSupport.SupportBlock;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.type.Category;
import mindustry.world.*;
import mindustry.world.meta.*;

import static mindustry.type.ItemStack.*;

public class ReinforcedTunnelSupport extends BlockDefinition{
    public static Block reinforcedTunnelSupport;

    public ReinforcedTunnelSupport(){
        name = "Reinforced Tunnel Support";
        description = "Stronger tunnel support with higher capacity and range. Stress still shows by color (green/yellow/orange/red pulse); overloaded tunnels collapse.";
    }

    @Override
    public Block create(){
        return reinforcedTunnelSupport = new SupportBlock("reinforced-tunnel-support", 36, 8){{
            requirements(Category.effect, with(Items.lead, 35, Items.graphite, 25, Items.metaglass, 15, Items.titanium, 20));
            health = 320;
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return TunnelSupport.tunnelSupport;
    }

    @Override
    public Content menuAfter(){
        return TunnelSupport.tunnelSupport;
    }
}
