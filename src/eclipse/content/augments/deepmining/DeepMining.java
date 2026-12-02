package eclipse.content.augments.deepmining;

import eclipse.content.augments.*;
import eclipse.content.augments.AugmentModule.*;
import eclipse.content.machines.advancedmoduleassembler.*;
import eclipse.content.machines.aetheritemoduleforge.*;
import eclipse.content.machines.basicmoduleassembler.*;
import eclipse.content.machines.experimentalaugmentationfacility.*;
import eclipse.defs.*;
import mindustry.content.*;

import static eclipse.content.augments.AugmentContent.*;
import static eclipse.content.materials.EclipseItems.*;
import static eclipse.content.materials.aetherite.Aetherite.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static mindustry.type.ItemStack.*;

public class DeepMining extends ModuleFamily{
    public static AugmentModule deepMining1, deepMining2, deepMining3, deepMining5, deepMining4;

    public DeepMining(){
        text("deep-mining-1", "Deep Mining I",
            "Drills mine 20% faster.");
        text("deep-mining-2", "Deep Mining II",
            "Drills mine 40% faster.");
        text("deep-mining-3", "Deep Mining III",
            "Drills mine 60% faster.");
        text("deep-mining-5", "Deep Mining V",
            "Aetherite-powered. Drills mine twice as fast.");
        text("deep-mining-4", "Deep Mining IV",
            "Experimental. Drills mine 80% faster.");
        wiki = """
            Drills mine faster.
            """;
    }

    @Override
    public void create(){
        deepMining1 = module("deep-mining-1", ModuleCategory.mining, 1, 0.4f, 360f, with(Items.graphite, 15, Items.silicon, 15, Items.titanium, 10),
            m -> { m.speedBonus = 0.2f; m.fit = drills; });
        deepMining2 = module("deep-mining-2", ModuleCategory.mining, 2, 0.8f, 600f, with(tungstenCarbide, 5, microchip, 5, Items.titanium, 15),
            m -> { m.speedBonus = 0.4f; m.fit = drills; });
        deepMining3 = module("deep-mining-3", ModuleCategory.mining, 3, 1.2f, 900f, with(tungstenCarbide, 10, microchip, 10, superalloy, 8),
            m -> { m.speedBonus = 0.6f; m.fit = drills; });
        deepMining5 = module("deep-mining-5", ModuleCategory.mining, 5, 2f, 1200f, with(aetherite, 15, Items.phaseFabric, 10, tungstenCarbide, 20),
            m -> { m.speedBonus = 1f; m.fit = drills; });
        deepMining4 = module("deep-mining-4", ModuleCategory.mining, 4, 2f, 1200f, with(microchip, 20, Items.phaseFabric, 10, tungstenCarbide, 20),
            m -> { m.speedBonus = 0.8f; m.fit = drills; });
    }

    @Override
    public void research(Research r){
        r.after(BasicModuleAssembler.basicModuleAssembler, deepMining1);
        r.after(AdvancedModuleAssembler.advancedModuleAssembler, deepMining2);
        r.after(deepMining2, deepMining3);
        r.after(AetheriteModuleForge.aetheriteForge, deepMining5);
        r.after(ExperimentalAugmentationFacility.experimentalFacility, deepMining4);
    }
}
