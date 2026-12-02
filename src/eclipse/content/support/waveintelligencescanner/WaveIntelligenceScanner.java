package eclipse.content.support.waveintelligencescanner;

import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;

import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.glass.Glass.*;
import static mindustry.type.ItemStack.*;

public class WaveIntelligenceScanner extends BlockDefinition{
    public static Block waveScanner;

    public WaveIntelligenceScanner(){
        name = "Wave Intelligence Scanner";
        description = "While powered, analyses the next enemy wave: unit types, counts, shields and bosses, and the time left. Tap it for the report. To show the wave on screens, select the scanner and tap up to 4 logic displays within 12 tiles. Information only; it never changes the wave.";
        wiki = """
            While powered, shows the next wave: unit types, counts, shields and bosses, and the time left. Tap it for the report. To show the wave on screens, select the scanner and tap up to 4 logic displays within 12 blocks. It never changes the wave.
            """;
    }

    @Override
    public Block create(){
        return waveScanner = new WaveScanner("wave-intelligence-scanner"){{
            requirements(Category.logic, with(Items.silicon, 60, Items.titanium, 40, reinforcedGlass, 20, circuitBoard, 5, sensor, 4));
            size = 2;
            health = 300;
            consumePower(0.5f);
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.mender;
    }

    @Override
    public Content menuAfter(){
        return Blocks.largeLogicDisplay;
    }
}
