package eclipse.qol.production;

import arc.*;
import arc.graphics.*;
import arc.scene.ui.layout.*;
import arc.struct.*;
import arc.util.*;
import eclipse.qol.common.*;
import mindustry.gen.*;
import mindustry.ui.*;
import mindustry.world.*;

import static eclipse.qol.common.QolStyles.*;
import static eclipse.qol.common.Numbers.*;
import static eclipse.qol.production.ProductionDialog.*;
import static mindustry.Vars.*;

/** The production panel's Power tab: generation, use and who makes and uses it. */
class ProductionPower{
    final ProductionDialog dialog;

    ProductionPower(ProductionDialog dialog){
        this.dialog = dialog;
    }

    void powerView(){
        float m = ProductionStats.powerMade, u = ProductionStats.powerUsed, sat = ProductionStats.satisfaction;
        dialog.right.table(tiles -> {
            tiles.left();
            boolean low = sat < 0.999f;
            dialog.tile(tiles, Icon.upload, "eclipse-production.col.made", power(m), madeColor,
                Core.bundle.format("eclipse-production.generators-n", count(ProductionStats.generatorCount)));
            dialog.tile(tiles, Icon.download, "eclipse-production.col.used", power(u), usedColor,
                Core.bundle.format("eclipse-production.consumers-n", count(ProductionStats.consumerCount)));
            dialog.tile(tiles, Icon.chartBar, "eclipse-production.col.net", signed(m - u, power(m - u)), netColor(m - u, Math.max(m, u)), "");
            float cap = ProductionStats.powerCapacity;
            bar(dialog.tile(tiles, Icon.box, "eclipse-production.stored", shortNumber(ProductionStats.powerStored), Color.white,
                Core.bundle.format("eclipse-production.of-capacity-power", shortNumber(cap))), cap <= 0f ? 0f : ProductionStats.powerStored / cap, accent);
            bar(dialog.tile(tiles, Icon.power, "eclipse-production.satisfaction", (int)(sat * 100) + "%", low ? bad : good,
                Core.bundle.get(low ? "eclipse-production.satisfaction.low" : "eclipse-production.satisfaction.ok")), sat, low ? bad : good);
        }).growX().padBottom(10f).row();
        dialog.right.table(card(), g -> {
            ProductionGraphs.legend(g);
            g.add(new ProductionGraphs.LineGraph(() -> ProductionStats.powerHistory(true), () -> ProductionStats.powerHistory(false))).grow().minHeight(150f);
        }).growX().height(200f).padBottom(10f).row();
        dialog.right.table(lists -> {
            lists.top().left();
            lists.table(l -> powerShares(l, "eclipse-production.generators", ProductionStats.powerByGenerator,
                ProductionStats.generatorCount, madeColor)).grow().top().padRight(16f);
            lists.table(l -> powerShares(l, "eclipse-production.consumers", ProductionStats.powerByConsumer, ProductionStats.consumerCount, usedColor)).grow().top();
        }).grow();
    }

    static int count(ObjectIntMap<Block> counts){
        int n = 0;
        for(var e : counts) n += e.value;
        return n;
    }

    void powerShares(Table t, String key, ObjectFloatMap<Block> power, ObjectIntMap<Block> counts, Color color){
        t.top().left();
        QolWidgets.header(t, Core.bundle.get(key));
        Seq<Block> blocks = power.keys().toSeq().sort(Structs.comparingFloat(b -> -power.get(b, 0f)));
        if(blocks.isEmpty()){
            t.add("[lightgray]-").left().row();
            return;
        }
        float total = 0f;
        for(var e : power) total += e.value;
        Table rows = new Table().top().left();
        for(Block b : blocks){
            float v = power.get(b, 0f), share = total <= 0f ? 0f : v / total;
            shareRow(rows, b, b.localizedName + "  [lightgray]×" + counts.get(b, 0) + "  " + (int)(share * 100) + "%", share, power(v), color);
        }
        t.pane(Styles.smallPane, rows).grow().top().get().setScrollingDisabledX(true);
    }
}
