package eclipse.setup;

import arc.struct.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;

import static eclipse.content.augments.AugmentContent.*;
import static eclipse.content.materials.EclipseItems.*;
import static eclipse.content.materials.tungsten.Tungsten.*;
import static eclipse.content.materials.vanadium.Vanadium.*;
import static mindustry.Vars.*;

/**
 * Places ECLIPSE content next to the vanilla content it extends, in progression order, instead of at the end of the lists.
 * The build menu, core inventory and database all list content in id order, so this reorders the content lists and renumbers ids.
 * Saves and maps store a name map, so existing saves load correctly with the new ids.
 * Must run at the end of loadContent, before content.init().
 */
public class MenuOrder{
    /** anchor -> content placed directly after it, in order. Placed content can itself be an anchor. */
    static final ObjectMap<Content, Seq<Content>> placements = new ObjectMap<>();
    static final ObjectSet<Content> placed = new ObjectSet<>();

    public static void load(){
        //everything defined in its own folder says where it goes (BlockDefinition.menuAfter, ContentFamily.menu)
        for(BlockDefinition def : Definitions.blocks) after(def.menuAfter(), def.block);
        for(ContentFamily family : Definitions.allFamilies()) family.menu((anchor, contents) -> after(anchor, contents));
        //vanilla tungsten and carbide sit among ECLIPSE's metals (augmentation modules stay at the end of the items, as their own group)
        after(vanadium, tungsten);
        after(hotTungstenCarbide, tungstenCarbide);

        apply(ContentType.block);
        apply(ContentType.item);
        apply(ContentType.liquid);
    }

    /** Whether this content has a fixed place (used by the test to catch new content that was never placed). */
    public static boolean isPlaced(Content c){
        return placed.contains(c);
    }

    static void after(Content anchor, Content... list){
        for(Content c : list){
            if(c == null || !placed.add(c)) throw new IllegalStateException("ECLIPSE: content placed twice or null after " + anchor);
        }
        placements.get(anchor, Seq::new).addAll(list);
    }

    static void apply(ContentType type){
        Seq<Content> all = content.getBy(type);
        Seq<Content> result = new Seq<>(all.size);
        for(Content c : all){
            if(!placed.contains(c)) add(result, c);
        }
        if(result.size != all.size) throw new IllegalStateException("ECLIPSE: menu order lost content of type " + type + " (anchor missing?)");
        all.set(result);
        for(int i = 0; i < all.size; i++) all.get(i).id = (short)i;
    }

    static void add(Seq<Content> result, Content c){
        result.add(c);
        Seq<Content> next = placements.get(c);
        if(next != null) for(Content n : next) add(result, n);
    }
}
