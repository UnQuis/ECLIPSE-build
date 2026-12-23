package eclipse.ui;

import arc.*;
import arc.struct.*;
import arc.util.*;
import eclipse.*;
import eclipse.content.augments.*;
import eclipse.qol.production.*;
import eclipse.systems.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.environment.*;

import static mindustry.Vars.*;

/**
 * The wiki's search: names first, and for the material that matches best, where it comes from and where it goes
 * (the ore mineral that yields it, the machines that make it, the ones that use it), each with the reason it matched.
 * Plain data, so the tests can check it without a UI.
 */
public class WikiSearch{
    /** One result: an entry (content or guide id) and why it matched. */
    public static class Hit{
        public @Nullable UnlockableContent content;
        public @Nullable String guide;
        public String reason;

        Hit(UnlockableContent content, String reason){
            this.content = content;
            this.reason = reason;
        }

        Hit(String guide, String reason){
            this.guide = guide;
            this.reason = reason;
        }
    }

    /** A titled group of results (bundle key of the title). */
    public static class Group{
        public String key;
        public final Seq<Hit> hits = new Seq<>();

        Group(String key){
            this.key = key;
        }

        void add(UnlockableContent content, String reason){
            hits.add(new Hit(content, reason));
        }
    }

    public static Seq<Group> search(String query, boolean unlockedOnly){
        Seq<Group> out = new Seq<>();
        String q = query.trim().toLowerCase();
        if(q.isEmpty()) return out;
        Group names = nameHits(q, unlockedOnly);
        if(names.hits.any()) out.add(names);
        //the best matching material: where it comes from and where it goes
        UnlockableContent mat = null;
        for(Hit h : names.hits) if((h.content instanceof Item && !(h.content instanceof AugmentModule)) || h.content instanceof Liquid){ mat = h.content; break; }
        if(mat != null) for(Group g : materialHits(mat)) if(g.hits.any()) out.add(g);
        Group guides = guideHits(q);
        if(guides.hits.any()) out.add(guides);
        return out;
    }

    /** Entries whose name contains the query: names starting with it first, then shorter names (closer matches). */
    static Group nameHits(String q, boolean unlockedOnly){
        Group names = new Group("eclipse-wiki.search.names");
        for(UnlockableContent c : EclipseWiki.entries()){
            if(unlockedOnly && !c.unlockedNow()) continue;
            if(c.localizedName.toLowerCase().contains(q)) names.add(c, WikiUI.kind(c, false));
        }
        names.hits.sort(h -> (h.content.localizedName.toLowerCase().startsWith(q) ? 0 : 1000) + h.content.localizedName.length());
        return names;
    }

    /** For a material: the ore minerals that yield it, the machines that make it and the ones that use it. */
    static Group[] materialHits(UnlockableContent mat){
        Group ore = new Group("eclipse-wiki.search.ore"), makes = new Group("eclipse-wiki.search.makes"), uses = new Group("eclipse-wiki.search.uses");
        String yieldsIt = Core.bundle.format("eclipse-wiki.search.yields", mat.localizedName);
        for(Block b : content.blocks()){
            if(b instanceof OreBlock o && o.itemDrop != null && o.itemDrop != mat && EclipseMod.owns(b) && yields(o.itemDrop, mat)) ore.add(o.itemDrop, yieldsIt);
            if(!b.isVisible() || b instanceof OreBlock) continue;
            if(MaterialUse.makes(b, mat)) makes.add(b, from(b, mat));
            if(MaterialUse.uses(b, mat)) uses.add(b, into(b, mat));
        }
        return new Group[]{ore, makes, uses};
    }

    /** Guides with the query in their title, then those with it in their text. */
    static Group guideHits(String q){
        Group guides = new Group("eclipse-wiki.search.guides");
        String byName = Core.bundle.get("eclipse-wiki.search.name"), byText = Core.bundle.get("eclipse-wiki.search.text");
        for(WikiTexts.Guide g : WikiTexts.guides()) if(g.title.toLowerCase().contains(q)) guides.hits.add(new Hit(g.id, byName));
        for(WikiTexts.Guide g : WikiTexts.guides()) if(!g.title.toLowerCase().contains(q) && g.text.toLowerCase().contains(q)) guides.hits.add(new Hit(g.id, byText));
        return guides;
    }

    /** True if some machine turns this ore mineral into the material. */
    static boolean yields(Item mineral, UnlockableContent mat){
        for(Block b : content.blocks()){
            for(MachineIO job : MachineIO.jobs(b)) if(job.in.any() && job.in.first().item == mineral && job.makes(mat)) return true;
        }
        return false;
    }

    /** "from Pentlandite": the first input of the recipe that makes it. */
    static String from(Block b, UnlockableContent mat){
        for(MachineIO job : MachineIO.jobs(b)){
            if(!job.makes(mat)) continue;
            if(job.in.any()) return Core.bundle.format("eclipse-wiki.search.from", job.in.first().item.localizedName);
            if(job.liqIn.any()) return Core.bundle.format("eclipse-wiki.search.from", job.liqIn.first().liquid.localizedName);
        }
        return "";
    }

    /** "for Hot Superalloy": the product of the first recipe that uses it. */
    static String into(Block b, UnlockableContent mat){
        for(MachineIO job : MachineIO.jobs(b)){
            if(job.needs(mat) && job.product() != null) return Core.bundle.format("eclipse-wiki.search.for", job.product().localizedName);
        }
        return "";
    }

}
