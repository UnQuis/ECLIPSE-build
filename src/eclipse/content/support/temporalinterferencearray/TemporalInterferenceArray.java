package eclipse.content.support.temporalinterferencearray;

import arc.graphics.*;
import eclipse.content.support.*;
import eclipse.content.support.wavedisruptionarray.*;
import eclipse.defs.*;
import eclipse.setup.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.aetherite.Aetherite.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.platinum.Platinum.*;
import static eclipse.content.materials.polymers.Polymers.*;
import static eclipse.content.materials.surgesuperalloy.SurgeSuperalloy.*;
import static mindustry.type.ItemStack.*;

public class TemporalInterferenceArray extends BlockDefinition{
    public static Block temporalArray;

    public TemporalInterferenceArray(){
        name = "Temporal Interference Array";
        description = "Once fully charged, tap and activate to delay the incoming wave by 50 seconds. Only before the wave arrives. Shares its lockout with the Wave Disruption Array, then locks both for 4 waves.";
        wiki = """
            A stronger wave delay: 50 seconds. It shares the lockout with the Wave Disruption Array, then locks both for 4 waves.
            """;
    }

    @Override
    public Block create(){
        return temporalArray = new WaveDisruptionArray("temporal-interference-array"){{
            drawer = new DrawMulti(new DrawDefault(), new DrawRegion("-ring-a", 0.8f, true), new DrawRegion("-ring-b", -1.3f, true),
                new DrawGlowRegion(){{ color = EclipsePal.jamming; }});
            requirements(Category.effect, with(Items.phaseFabric, 100, platinum, 60, surgeSuperalloy, 60, superconductor, 40, experimentalCore, 10, carbonComposite, 60));
            size = 4;
            health = 1800;
            delay = 50f * 60f;
            lockWaves = 4;
            chargeTime = 90f * 60f;
            fieldColor = Color.valueOf("7fe0ff");
            consumePower(12f);
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return WaveDisruptionArrayDefinition.waveDisruptionArray;
    }

    @Override
    public Content menuAfter(){
        return WaveDisruptionArrayDefinition.waveDisruptionArray;
    }
}
