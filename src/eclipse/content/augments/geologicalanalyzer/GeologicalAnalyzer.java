package eclipse.content.augments.geologicalanalyzer;

import eclipse.content.augments.*;
import eclipse.content.augments.AugmentModule.*;
import eclipse.content.machines.basicmoduleassembler.*;
import eclipse.defs.*;
import java.util.*;
import mindustry.content.*;

import static eclipse.content.augments.AugmentContent.*;
import static mindustry.type.ItemStack.*;

public class GeologicalAnalyzer extends ModuleFamily{
    public static AugmentModule geologicalAnalyzer;

    public GeologicalAnalyzer(){
        text("geological-analyzer", "Geological Analyzer",
            "Surveys every deposit within 10 tiles of the drill. Hover over the coupler to see the results.");
        wiki = """
            Surveys every deposit within 10 tiles of the drill. Hover over the coupler to see what is there and how much.
            """;
    }

    @Override
    public void create(){
        geologicalAnalyzer = module("geological-analyzer", ModuleCategory.mining, 1, 0.1f, 360f, with(Items.silicon, 20, Items.lead, 15, Items.metaglass, 10),
            m -> { m.analyzer = true; m.fit = drills; });
    }

    @Override
    public void research(Research r){
        r.after(BasicModuleAssembler.basicModuleAssembler, geologicalAnalyzer);
    }
}
