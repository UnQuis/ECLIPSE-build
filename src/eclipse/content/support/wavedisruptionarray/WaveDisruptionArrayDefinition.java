package eclipse.content.support.wavedisruptionarray;

import eclipse.content.support.*;
import eclipse.content.support.unitshieldbeacon.*;
import eclipse.content.support.waveintelligencescanner.*;
import eclipse.defs.*;
import eclipse.setup.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.glass.Glass.*;
import static eclipse.content.materials.lead.Lead.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static mindustry.type.ItemStack.*;

public class WaveDisruptionArrayDefinition extends BlockDefinition{
    public static Block waveDisruptionArray;

    public WaveDisruptionArrayDefinition(){
        name = "Wave Disruption Array";
        description = "Once fully charged, tap and activate to delay the incoming wave by 20 seconds. Only before the wave arrives, and only on maps with a wave timer. All arrays share one lockout of 2 waves, so delays never stack.";
        wiki = """
            When fully charged, tap Activate to delay the incoming wave by 20 seconds. Only before the wave arrives, and only on maps with a wave timer. All arrays share a lockout of 2 waves, so you cannot chain delays.
            """;
    }

    @Override
    public Block create(){
        return waveDisruptionArray = new WaveDisruptionArray("wave-disruption-array"){{
            requirements(Category.effect, with(microchip, 30, emitter, 4, leadAcidCell, 20, reinforcedGlass, 40, controlUnit, 5, superalloyFrame, 5));
            size = 3;
            health = 800;
            consumePower(4f);
            drawer = new DrawMulti(new DrawDefault(), new DrawGlowRegion(){{ color = EclipsePal.heatGlow; }},
                new DrawRegion("-antennas", 0.4f, true), new DrawRegion("-emitter"));
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return WaveIntelligenceScanner.waveScanner;
    }

    @Override
    public Content menuAfter(){
        return UnitShieldBeaconDefinition.unitShieldBeacon;
    }
}
