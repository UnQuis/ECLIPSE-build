package eclipse.content.logistics.controlledsplitter;

import eclipse.content.logistics.*;
import eclipse.content.logistics.distributionhub.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;

import static eclipse.content.materials.copper.Copper.*;
import static mindustry.type.ItemStack.*;

public class ControlledSplitterDefinition extends BlockDefinition{
    public static Block controlledSplitter;

    public ControlledSplitterDefinition(){
        name = "Controlled Splitter";
        description = "Splits one line (from the back) across left, front and right: evenly, by ratio (e.g. 2:1), or by priority. Blocked branches are skipped; nothing is lost.\nHandles 30 items/s.";
        wiki = """
            Splits one line across left, front and right: evenly, by ratio (weights 0-3, for example 2:1) or by priority. Blocked branches are skipped, so nothing jams.
            """;
    }

    @Override
    public Block create(){
        return controlledSplitter = new ControlledSplitter("controlled-splitter"){{
            requirements(Category.distribution, with(Items.lead, 4, Items.copper, 4, Items.graphite, 2, Items.silicon, 2, copperGear, 2));
            health = 80;
            maxBranches = 3;
            itemsPerSecond = 30f;
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.router;
    }

    @Override
    public Content menuAfter(){
        return DistributionHub.distributionHub;
    }
}
