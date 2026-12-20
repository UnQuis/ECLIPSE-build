package eclipse.ui;

import arc.*;
import arc.scene.ui.layout.*;
import arc.util.*;
import eclipse.content.machines.*;
import eclipse.qol.common.*;
import eclipse.qol.production.*;

import static eclipse.ui.EclipseStyles.*;

/** The Codex's widgets: the shared ones ({@link QolWidgets}), and a recipe tier's tag and a chain's summary line. */
public class EclipseWidgets extends QolWidgets{

    /** A recipe tier as a tag: its numeral and the power it needs, in the tier's colour. */
    public static void tierTag(Table t, int tier){
        tag(t, Core.bundle.format("eclipse-wiki.tag.tier-power", RecipeCrafter.roman(tier), Strings.autoFixed(RecipeCrafter.tierPower[tier] * 60f, 0)), tierColor(tier));
    }

    /** Under a production chain: the power its machines need and the highest tier among them. */
    public static void chainSummary(Table host, RecipeTree.Step root){
        int tier = RecipeTree.maxTier(root);
        host.table(t -> {
            t.left();
            tag(t, Core.bundle.format("eclipse-wiki.chain.power", Strings.autoFixed(RecipeTree.power(root) * 60f, 0)), accent);
            if(tier > 0) tierTag(t, tier);
        }).left().padTop(8f).row();
    }
}
